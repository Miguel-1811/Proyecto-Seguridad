/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Control;

import java.util.regex.Pattern;

/**
 *
 * @author urias
 */
public class Validaciones {
    public static final Pattern USUARIO =
        Pattern.compile("^[A-Za-z0-9_]{4,16}$");
    public static final Pattern CORREO =
        Pattern.compile("^[A-Za-z0-9._%+-]+@potros\\.itson\\.edu\\.mx$");
    public static final Pattern CLAVE = 
        Pattern.compile("^(?!.*\\s)(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^\\w\\s]).{8,20}$");
    
    
    public static final String MsgUsuario = "Solo se aceptan de 4 a 16 caracteres(solo letras, numeros, y guion bajo).";
    public static final String MsgCorreo = "Formato invalido (Ejemplo: nombreId@potros.itson.edu.mx).";
    public static final String MsgClave = "Solo se aceptan de 8 a 20 caracteres(sin espacios, con mayusculas, minisculas).";
    
    public static boolean usuarioValido(String s){
        return s != null && USUARIO.matcher(s).matches();
    }
    
    public static boolean correoValido(String s){
        return s != null && CORREO.matcher(s).matches();
    }
    
    public static boolean claveValido(String s){
        return s != null && CLAVE.matcher(s).matches();
    }
    
    public static String sanitizacion(String ex){
        if (ex == null) {
            return "";
        }
        return ex.replaceAll("\\p{Cntrl}<>\"'&;|\\\\]", "").trim();
    }
}
