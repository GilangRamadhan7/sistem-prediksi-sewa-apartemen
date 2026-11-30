package view;

import config.KoneksiDatabase;
import java.awt.Component;
import java.awt.GridLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public final class KoneksiDialog {

    private KoneksiDialog() {
    }

    public static boolean tampil(Component parent) {
        KoneksiDatabase k = KoneksiDatabase.getInstance();
        JTextField host = new JTextField(k.host, 14), port = new JTextField(k.port, 14),
                name = new JTextField(k.name, 14), user = new JTextField(k.user, 14);
        JPasswordField pass = new JPasswordField(k.pass, 14);
        JComboBox<String> drv = new JComboBox<String>(KoneksiDatabase.DRIVERS);
        drv.setSelectedIndex(k.driverIdx);
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Driver / Library"));
        p.add(drv);
        p.add(new JLabel("Host"));
        p.add(host);
        p.add(new JLabel("Port"));
        p.add(port);
        p.add(new JLabel("Nama Database"));
        p.add(name);
        p.add(new JLabel("Username"));
        p.add(user);
        p.add(new JLabel("Password"));
        p.add(pass);
        if (JOptionPane.showConfirmDialog(parent, p, "Pengaturan Koneksi MySQL", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return false;
        }
        k.driverIdx = drv.getSelectedIndex();
        k.host = host.getText().trim();
        k.port = port.getText().trim();
        k.name = name.getText().trim();
        k.user = user.getText().trim();
        k.pass = new String(pass.getPassword());
        return true;
    }
}
