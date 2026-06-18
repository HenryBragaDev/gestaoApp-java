package manager;

import javax.swing.JFrame;
import java.util.HashMap;
import java.util.Map;

public class ScreenManager {

    private static Map<String, JFrame> telas = new HashMap<>();

    public static void abrirTela(String nome, JFrame tela) {
        if (telas.containsKey(nome) && telas.get(nome).isDisplayable()) {
            telas.get(nome).toFront();
            telas.get(nome).requestFocus();
            return;
        }
        telas.put(nome, tela);
        tela.setVisible(true);
    }
}
