/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.avanceseguridad;

import DAO.UsuarioDAO;
import java.sql.SQLException;

import Control.Validaciones;
import DAO.CandidatoDAO;
import DAO.EleccionDAO;
import DAO.PadronDAO;
import DAO.VotoDAO;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;

import java.net.ServerSocket;
import java.net.Socket;

import java.nio.charset.StandardCharsets;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;

/**
 *
 * @author urias
 */
public class ServerTCP {

    public static final int PORT = 7777;

    public static final int MAX_CLIENTS = 10;

    private static final int TIMEOUT_LOGIN = 30000;

    private final Semaphore espacios
            = new Semaphore(MAX_CLIENTS, true);

    private final Map<String, ClientHandler> clientes
            = new ConcurrentHashMap<>();

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    
    private final EleccionDAO eleccionDAO = new EleccionDAO();
    
    private final CandidatoDAO candidatoDAO = new CandidatoDAO();
    
    private final PadronDAO padronDAO = new PadronDAO();
    
    private final VotoDAO votoDAO = new VotoDAO();

    private ServerSocket serverSocket;

    private volatile boolean ejecutando = true;

    public ServerTCP() throws IOException {

        serverSocket = new ServerSocket(PORT);

        System.out.println("=================================");
        System.out.println("       SERVIDOR TCP INICIADO     ");
        System.out.println("=================================");

        System.out.println("Puerto: " + PORT);
        System.out.println("Maximo de clientes: " + MAX_CLIENTS);
        System.out.println("Esperando conexiones...\n");
    }

    public void start() {

        try {

            while (ejecutando) {

                Socket socket = serverSocket.accept();

                if (!espacios.tryAcquire()) {

                    PrintWriter rechazo = new PrintWriter(
                            new OutputStreamWriter(
                                    socket.getOutputStream(),
                                    StandardCharsets.UTF_8), true);

                    rechazo.println("ERROR|SERVIDOR_LLENO");

                    socket.close();

                    System.out.println("[RECHAZADO] Servidor lleno.");

                    continue;
                }

                System.out.println("[NUEVA CONEXION] "
                        + socket.getInetAddress().getHostAddress());

                Thread hilo = new Thread(
                        new ClientHandler(socket));

                hilo.start();
            }

        } catch (IOException ex) {

            if (ejecutando) {
                System.out.println("Error del servidor: " + ex.getMessage());
            }

        } finally {

            stop();
        }
    }

    public void stop() {

        ejecutando = false;

        try {

            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }

        } catch (IOException ex) {

            System.out.println("Error al cerrar servidor.");
        }
    }

    private class ClientHandler implements Runnable {

        private final Socket socket;

        private BufferedReader in;
        private PrintWriter out;

        private String username;

        private String rol;

        private boolean registrado = false;
        private boolean espacioLiberado = false;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {

            try {

                socket.setSoTimeout(TIMEOUT_LOGIN);

                in = new BufferedReader(
                        new InputStreamReader(
                                socket.getInputStream(),
                                StandardCharsets.UTF_8));

                out = new PrintWriter(
                        new OutputStreamWriter(
                                socket.getOutputStream(),
                                StandardCharsets.UTF_8), true);

                // Recibir datos del Login.
                String login = in.readLine();

                if (login == null) {
                    return;
                }

                String[] datos = login.split("\\|", 4);

                if (datos.length != 4
                        || !datos[0].equals("LOGIN")
                        || !Validaciones.usuarioValido(datos[1])
                        || !Validaciones.correoValido(datos[2])
                        || !Validaciones.claveValido(datos[3])) {

                    enviar("ERROR|DATOS_INVALIDOS");

                    return;
                }

                //Verificar los datos de la base de datos 
                String usuarioRecibido = datos[1];
                String correoRecibido = datos[2];
                String claveRecibida = datos[3];

                try {

                    rol = usuarioDAO.autenticar(
                            usuarioRecibido,
                            correoRecibido,
                            claveRecibida
                    );

                    if (rol == null) {

                        enviar("ERROR|CREDENCIALES_INCORRECTAS");

                        return;
                    }

                } catch (SQLException ex) {

                    System.out.println("Error al consultar MySQL: "
                            + ex.getMessage());

                    enviar("ERROR|ERROR_BASE_DATOS");

                    return;
                }

                //Cambio aqui
                //------------------------------------------------------------------------------------------------------
                username = usuarioRecibido;

                if (clientes.putIfAbsent(username, this) != null) {

                    enviar("ERROR|USUARIO_EN_USO");

                    return;
                }

                registrado = true;

                socket.setSoTimeout(0);

                enviar("OK|" + username + "|" + rol);

                System.out.println("[USUARIO CONECTADO] " + username + "-" + rol);

                mostrarEstado();

                //broadcast("[SISTEMA] " + username + " se ha conectado.");

                String linea;

                while ((linea = in.readLine()) != null) {

                    if (linea.equalsIgnoreCase("SALIR")) {
                        break;
                    }

                    //Ahora el administrador puede registrar votantes pero no esta completo
                    // modificarlo por si acaso
                    if (linea.startsWith("REGISTRAR_VOTANTE|")) {

                        if (!"ADMINISTRADOR".equals(rol)) {

                            enviar("ERROR|ACCESO_DENEGADO");

                            continue;
                        }

                        String[] registro = linea.split("\\|", 4);

                        if (registro.length != 4
                                || !Validaciones.usuarioValido(registro[1])
                                || !Validaciones.correoValido(registro[2])
                                || !Validaciones.claveValido(registro[3])) {

                            enviar("ERROR|DATOS_INVALIDOS");

                            continue;
                        }

                        try {

                            boolean resultado = usuarioDAO.registrar(
                                    registro[1],
                                    registro[2],
                                    registro[3]
                            );

                            if (resultado) {

                                enviar("REGISTRO|OK");

                                System.out.println(
                                        "[NUEVO VOTANTE] " + registro[1]
                                );

                            } else {

                                enviar("ERROR|REGISTRO_FALLIDO");
                            }

                        } catch (SQLException ex) {

                            // Error 1062: usuario o correo duplicado
                            if (ex.getErrorCode() == 1062) {

                                enviar("ERROR|USUARIO_CORREO_EXISTENTE");

                            } else {

//                                System.out.println(
//                                        "Error al registrar votante."
//                                );
//
//                                enviar("ERROR|ERROR_BASE_DATOS");
                                System.out.println("================================");
                                System.out.println("ERROR AL AUTENTICAR USUARIO:");
                                ex.printStackTrace();
                                System.out.println("================================");

                                enviar("ERROR|ERROR_BASE_DATOS");
                            }
                        }

                        continue;
                    }
                    //------------------------------------------------------------------------------------
                    //AQUI TERMINA
                    
                    // --- GESTIÓN DE PADRÓN ELECTORAL ---
                    if (linea.startsWith("ASIGNAR_PADRON|")) {
                        if (!"ADMINISTRADOR".equals(rol)) {
                            enviar("ERROR|ACCESO_DENEGADO");
                            continue;
                        }
                        String[] partes = linea.split("\\|", 3);
                        if (partes.length != 3) {
                            enviar("ERROR|DATOS_INVALIDOS");
                            continue;
                        }
                        try {
                            int idEleccion = Integer.parseInt(partes[1]);
                            int idUsuario = Integer.parseInt(partes[2]);
                            String res = padronDAO.asignarVotante(idEleccion, idUsuario);
                            if ("OK".equals(res)) {
                                System.out.println("[PADRON] Usuario " + idUsuario + " asignado a eleccion " + idEleccion);
                                enviar("OK|ASIGNADO_PADRON");
                            } else {
                                enviar(res);
                            }
                        } catch (NumberFormatException e) {
                            enviar("ERROR|ID_INVALIDO");
                        } catch (SQLException ex) {
                            if (ex.getErrorCode() == 1062) {
                                enviar("ERROR|YA_ESTA_EN_PADRON");
                            } else {
                                enviar("ERROR|ERROR_BASE_DATOS");
                            }
                        }
                        continue;
                    }

                    if (linea.startsWith("LISTAR_PADRON|")) {
                        if (!"ADMINISTRADOR".equals(rol)) {
                            enviar("ERROR|ACCESO_DENEGADO");
                            continue;
                        }
                        try {
                            int idEleccion = Integer.parseInt(linea.split("\\|", 2)[1]);
                            List<String> lista = padronDAO.listarPadronPorEleccion(idEleccion);
                            if (lista.isEmpty()) {
                                enviar("PADRON|VACIO");
                            } else {
                                enviar("PADRON|" + String.join("#", lista));
                            }
                        } catch (NumberFormatException e) {
                            enviar("ERROR|ID_INVALIDO");
                        } catch (SQLException ex) {
                            enviar("ERROR|ERROR_BASE_DATOS");
                        }
                        continue;
                    }

                    if (linea.startsWith("REMOVER_PADRON|")) {
                        if (!"ADMINISTRADOR".equals(rol)) {
                            enviar("ERROR|ACCESO_DENEGADO");
                            continue;
                        }
                        try {
                            int idPadron = Integer.parseInt(linea.split("\\|", 2)[1]);
                            String res = padronDAO.removerDelPadron(idPadron);
                            if ("OK".equals(res)) {
                                enviar("OK|REMOVIDO_PADRON");
                            } else {
                                enviar(res);
                            }
                        } catch (NumberFormatException e) {
                            enviar("ERROR|ID_INVALIDO");
                        } catch (SQLException ex) {
                            enviar("ERROR|ERROR_BASE_DATOS");
                        }
                        continue;
                    }
                    
                    // --- RESULTADOS, VERIFICACIÓN DE INTEGRIDAD Y BITÁCORA ---
                    if (linea.startsWith("RESULTADOS_ELECCION|")) {
                        try {
                            int idEleccion = Integer.parseInt(linea.split("\\|", 2)[1]);
                            String estado = eleccionDAO.obtenerEstado(idEleccion);
                            if (estado == null) {
                                enviar("ERROR|ELECCION_NO_EXISTE");
                                continue;
                            }
                            // Si es votante, solo puede ver si está CERRADA o PUBLICADA
                            if (!"ADMINISTRADOR".equals(rol) && !"CERRADA".equals(estado) && !"PUBLICADA".equals(estado)) {
                                enviar("ERROR|ELECCION_AUN_NO_CERRADA");
                                continue;
                            }
                            List<String> conteo = votoDAO.obtenerConteoPorEleccion(idEleccion);
                            List<String> hashes = votoDAO.listarHashesPorEleccion(idEleccion);
                            String strConteo = conteo.isEmpty() ? "VACIO" : String.join("#", conteo);
                            String strHashes = hashes.isEmpty() ? "VACIO" : String.join("#", hashes);
                            enviar("RESULTADOS|" + estado + "|" + strConteo + "|" + strHashes);
                        } catch (NumberFormatException e) {
                            enviar("ERROR|ID_INVALIDO");
                        } catch (SQLException ex) {
                            enviar("ERROR|ERROR_BASE_DATOS");
                        }
                        continue;
                    }

                    if (linea.startsWith("VERIFICAR_CADENA|")) {
                        if (!"ADMINISTRADOR".equals(rol)) {
                            enviar("ERROR|ACCESO_DENEGADO");
                            continue;
                        }
                        try {
                            int idEleccion = Integer.parseInt(linea.split("\\|", 2)[1]);
                            String resultado = votoDAO.verificarIntegridadCadena(idEleccion);
                            enviar("CADENA|" + resultado);
                        } catch (NumberFormatException e) {
                            enviar("ERROR|ID_INVALIDO");
                        } catch (SQLException ex) {
                            enviar("ERROR|ERROR_BASE_DATOS");
                        }
                        continue;
                    }

                    if (linea.equals("LISTAR_BITACORA")) {
                        if (!"ADMINISTRADOR".equals(rol)) {
                            enviar("ERROR|ACCESO_DENEGADO");
                            continue;
                        }
                        try {
                            List<String> logs = votoDAO.listarBitacora();
                            if (logs.isEmpty()) {
                                enviar("BITACORA|VACIO");
                            } else {
                                enviar("BITACORA|" + String.join("#", logs));
                            }
                        } catch (SQLException ex) {
                            enviar("ERROR|ERROR_BASE_DATOS");
                        }
                        continue;
                    }
                    
                    // --- GESTIÓN DE CANDIDATOS ---
                    if (linea.startsWith("CREAR_CANDIDATO|")) {
                        if (!"ADMINISTRADOR".equals(rol)) {
                            enviar("ERROR|ACCESO_DENEGADO");
                            continue;
                        }
                        String[] partes = linea.split("\\|", 4);
                        if (partes.length != 4) {
                            enviar("ERROR|DATOS_INVALIDOS");
                            continue;
                        }
                        try {
                            int idEleccion = Integer.parseInt(partes[1]);
                            String nombre = Validaciones.sanitizacion(partes[2]);
                            String desc = Validaciones.sanitizacion(partes[3]);
                            if (nombre.isEmpty() || nombre.length() > 100) {
                                enviar("ERROR|NOMBRE_INVALIDO");
                                continue;
                            }
                            String res = candidatoDAO.registrarCandidato(idEleccion, nombre, desc);
                            if ("OK".equals(res)) {
                                System.out.println("[CANDIDATO CREADO] " + nombre + " en eleccion " + idEleccion);
                                enviar("OK|CANDIDATO_CREADO");
                            } else {
                                enviar(res);
                            }
                        } catch (NumberFormatException e) {
                            enviar("ERROR|ID_INVALIDO");
                        } catch (SQLException ex) {
                            enviar("ERROR|ERROR_BASE_DATOS");
                        }
                        continue;
                    }

                    if (linea.startsWith("LISTAR_CANDIDATOS|")) {
                        try {
                            int idEleccion = Integer.parseInt(linea.split("\\|", 2)[1]);
                            List<String> lista = candidatoDAO.listarCandidatosPorEleccion(idEleccion);
                            if (lista.isEmpty()) {
                                enviar("CANDIDATOS|VACIO");
                            } else {
                                enviar("CANDIDATOS|" + String.join("#", lista));
                            }
                        } catch (NumberFormatException e) {
                            enviar("ERROR|ID_INVALIDO");
                        } catch (SQLException ex) {
                            enviar("ERROR|ERROR_BASE_DATOS");
                        }
                        continue;
                    }

                    if (linea.startsWith("ELIMINAR_CANDIDATO|")) {
                        if (!"ADMINISTRADOR".equals(rol)) {
                            enviar("ERROR|ACCESO_DENEGADO");
                            continue;
                        }
                        try {
                            int idCandidato = Integer.parseInt(linea.split("\\|", 2)[1]);
                            String res = candidatoDAO.eliminarCandidato(idCandidato);
                            if ("OK".equals(res)) {
                                System.out.println("[CANDIDATO ELIMINADO] ID " + idCandidato);
                                enviar("OK|CANDIDATO_ELIMINADO");
                            } else {
                                enviar(res);
                            }
                        } catch (NumberFormatException e) {
                            enviar("ERROR|ID_INVALIDO");
                        } catch (SQLException ex) {
                            enviar("ERROR|ERROR_BASE_DATOS");
                        }
                        continue;
                    }
                    
                    
                    if (linea.equals("LISTAR_USUARIOS")) {
                        if (!"ADMINISTRADOR".equals(rol)) {
                            enviar("ERROR|ACCESO_DENEGADO");
                            continue;
                        }
                        try {
                            List<String> lista = usuarioDAO.listarUsuarios();
                            if (lista.isEmpty()) {
                                enviar("USUARIOS|VACIO");
                            } else {
                                enviar("USUARIOS|" + String.join("#", lista));
                            }
                        } catch (SQLException ex) {
                            enviar("ERROR|ERROR_BASE_DATOS");
                        }
                        continue;
                    }

                    if (linea.startsWith("DESBLOQUEAR_USUARIO|")) {
                        if (!"ADMINISTRADOR".equals(rol)) {
                            enviar("ERROR|ACCESO_DENEGADO");
                            continue;
                        }
                        try {
                            int idUsr = Integer.parseInt(linea.split("\\|", 2)[1]);
                            if (usuarioDAO.desbloquearUsuario(idUsr)) {
                                System.out.println("[USUARIO DESBLOQUEADO] ID " + idUsr + " por " + username);
                                enviar("OK|DESBLOQUEADO");
                            } else {
                                enviar("ERROR|NO_ENCONTRADO");
                            }
                        } catch (Exception ex) {
                            enviar("ERROR|DATOS_INVALIDOS");
                        }
                        continue;
                    }
                    
                    
                    // --- GESTIÓN DE ELECCIONES ---
                    if (linea.startsWith("CREAR_ELECCION|")) {
                        if (!"ADMINISTRADOR".equals(rol)) {
                            enviar("ERROR|ACCESO_DENEGADO");
                            continue;
                        }
                        String[] partes = linea.split("\\|", 3);
                        if (partes.length != 3) {
                            enviar("ERROR|DATOS_INVALIDOS");
                            continue;
                        }
                        String nombre = Validaciones.sanitizacion(partes[1]);
                        String desc = Validaciones.sanitizacion(partes[2]);
                        if (nombre.isEmpty() || nombre.length() > 100) {
                            enviar("ERROR|NOMBRE_INVALIDO");
                            continue;
                        }
                        try {
                            boolean ok = eleccionDAO.crearEleccion(nombre, desc);
                            if (ok) {
                                System.out.println("[ELECCION CREADA] " + nombre + " por " + username);
                                enviar("OK|ELECCION_CREADA");
                            } else {
                                enviar("ERROR|NO_SE_PUDO_CREAR");
                            }
                        } catch (SQLException ex) {
                            enviar("ERROR|ERROR_BASE_DATOS");
                        }
                        continue;
                    }

                    if (linea.equals("LISTAR_ELECCIONES")) {
                        try {
                            List<String> lista = eleccionDAO.listarElecciones();
                            if (lista.isEmpty()) {
                                enviar("ELECCIONES|VACIO");
                            } else {
                                enviar("ELECCIONES|" + String.join("#", lista));
                            }
                        } catch (SQLException ex) {
                            enviar("ERROR|ERROR_BASE_DATOS");
                        }
                        continue;
                    }

                    if (linea.startsWith("CAMBIAR_ESTADO_ELECCION|")) {
                        if (!"ADMINISTRADOR".equals(rol)) {
                            enviar("ERROR|ACCESO_DENEGADO");
                            continue;
                        }
                        String[] partes = linea.split("\\|", 3);
                        if (partes.length != 3) {
                            enviar("ERROR|DATOS_INVALIDOS");
                            continue;
                        }
                        try {
                            int idEleccion = Integer.parseInt(partes[1]);
                            String nuevoEstado = partes[2].trim();
                            String res = eleccionDAO.cambiarEstado(idEleccion, nuevoEstado);
                            if ("OK".equals(res)) {
                                System.out.println("[ELECCION " + idEleccion + "] Cambio a " + nuevoEstado + " por " + username);
                                enviar("OK|ESTADO_ACTUALIZADO");
                            } else {
                                enviar(res);
                            }
                        } catch (NumberFormatException e) {
                            enviar("ERROR|ID_INVALIDO");
                        } catch (SQLException ex) {
                            enviar("ERROR|ERROR_BASE_DATOS");
                        }
                        continue;
                    }

                    if (linea.startsWith("MSG|")) {

                        String mensaje = Validaciones.sanitizacion(
                                linea.substring(4));

                        if (!mensaje.isEmpty()) {

                            String hora = LocalDateTime.now().format(
                                    DateTimeFormatter.ofPattern(
                                            "yyyy-MM-dd HH:mm:ss"));

                            String mensajeFinal = "[" + hora + "] "
                                    + username + ": " + mensaje;

                            System.out.println(mensajeFinal);

                            broadcast(mensajeFinal);
                        }
                    }
                }

            } catch (IOException ex) {

                System.out.println("[DESCONECTADO] "
                        + (username == null ? "Cliente sin registrar" : username));

            } finally {

                if (registrado) {

                    clientes.remove(username, this);

                    //broadcast("[SISTEMA] " + username + " ha salido.");
                }

                try {

                    socket.close();

                } catch (IOException ex) {

                }

                liberarEspacio();

                mostrarEstado();
            }
        }

        private void enviar(String mensaje) {

            if (out != null) {
                out.println(mensaje);
            }
        }

        private synchronized void liberarEspacio() {

            if (!espacioLiberado) {

                espacioLiberado = true;

                espacios.release();
            }
        }
    }

    private void broadcast(String mensaje) {

        for (ClientHandler cliente : clientes.values()) {

            cliente.enviar(mensaje);
        }
    }

    private void mostrarEstado() {

        System.out.println("[ESTADO] Clientes conectados: "
                + clientes.size() + "/" + MAX_CLIENTS);

        System.out.println("---------------------------------");
    }

    public static void main(String[] args) {

        try {

            ServerTCP servidor = new ServerTCP();

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {

                System.out.println("\nCerrando servidor TCP...");

                servidor.stop();
            }));

            servidor.start();

        } catch (IOException ex) {

            System.out.println("No se pudo iniciar el servidor.");
            System.out.println(ex.getMessage());
        }
    }
}
