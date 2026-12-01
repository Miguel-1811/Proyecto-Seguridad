/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Entidades;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;

/**
 *
 * @author urias
 */
public class ClienteTCP {

    public interface escucha {

        void mensaje(String linea);

        void desconectado(boolean porServidor);
    }

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private volatile boolean cerradoLocal = false;

    public String conectar(String host, int puerto, String usuario, String correo, String clave) throws IOException {
        cerradoLocal = false;

        socket = new Socket();
        socket.connect(new InetSocketAddress(host, puerto), 5000);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
        out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);

        out.println("LOGIN|" + usuario + "|" + correo + "|" + clave);
        socket.setSoTimeout(10000);

        String respuesta;
        try {
            respuesta = in.readLine();
        } finally {
            socket.setSoTimeout(0);
        }

        if (respuesta == null) {
            respuesta = "ERROR|SIN_RESPUESTA";
        }
        if (!respuesta.startsWith("OK")) {
            cerrar();
        }
        return respuesta;
    }

    public void escuchar(final escucha escucha) {
        Thread hilo = new Thread(new Runnable() {
            public void run() {
                try {
                    String linea;
                    while ((linea = in.readLine()) != null) {
                        escucha.mensaje(linea);
                    }
                } catch (IOException ignorada) {
                } finally {
                    cerrar();
                    escucha.desconectado(!cerradoLocal);
                }
            }
        }, "escucha-servidor");
        hilo.setDaemon(true);
        hilo.start();
    }

    public void enviar(String texto) {
        if (out != null) {
            out.println("MSG|" + texto);
        }
    }

    public void salir() {
        cerradoLocal = true;
        if (out != null) {
            out.println("SALIR");
        }
        cerrar();
    }

    private void cerrar() {
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException ignorada) {
        }
    }

    /*
      Metodo que usaremos para solicitar usuarios por TCP
    */
    public synchronized String solicitar(String comando)
            throws IOException {

        if (socket == null || socket.isClosed()
                || out == null || in == null) {

            throw new IOException("No existe una conexión activa.");
        }

        out.println(comando);

        String respuesta = in.readLine();

        if (respuesta == null) {

            throw new IOException("El servidor cerró la conexión.");
        }

        return respuesta;
    }
}
