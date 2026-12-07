/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.utilidades;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/**
 *
 * @author andre
 */
public class Utilidades {
    
    public static String generarCifradoSHA256(String dato)
            throws RuntimeException{
        try{
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(dato.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            for(byte b: hash){
                String hexadecimal = Integer.toHexString(0xff & b);
                if(hexadecimal.length() == 1){
                    hexString.append('0');
                }
                hexString.append(hexadecimal);
            }
                return hexString.toString();
        }catch(NoSuchAlgorithmException | UnsupportedEncodingException ex){
            throw new RuntimeException("Error al cifrar la informacion");
        }
    }
    
    public static void generarAlerta(String tituloAlerta, String contenidoAlerta, Alert.AlertType tipoAlerta){
        Alert alerta = new Alert(tipoAlerta);
        alerta.setTitle(tituloAlerta);
        alerta.setHeaderText(null);
        alerta.setContentText(contenidoAlerta);
        alerta.showAndWait();
    }

    // Regresa true si el usuario oprime "Aceptar" y false si cancela
    public static boolean mostrarConfirmacion(String tituloAlerta, String contenidoAlerta){
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle(tituloAlerta);
        alerta.setHeaderText(null);
        alerta.setContentText(contenidoAlerta);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }

}
