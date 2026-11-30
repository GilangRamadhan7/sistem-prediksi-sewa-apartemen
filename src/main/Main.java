package main;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import view.MainFrame;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    for (UIManager.LookAndFeelInfo i : UIManager.getInstalledLookAndFeels()) {
                        if ("Nimbus".equals(i.getName())) {
                            UIManager.setLookAndFeel(i.getClassName());
                            break;
                        }
                    }
                } catch (Exception ignored) {
                }
                new MainFrame().setVisible(true);
            }
        });
    }
}
