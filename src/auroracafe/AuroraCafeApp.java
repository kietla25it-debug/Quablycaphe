package auroracafe;

import auroracafe.model.AppData;
import auroracafe.service.AuthService;
import auroracafe.service.CafeService;
import auroracafe.store.DataStore;
import auroracafe.store.FileStore;
import auroracafe.store.MySqlConfig;
import auroracafe.store.MySqlStore;
import auroracafe.ui.LoginFrame;
import java.nio.file.Path;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class AuroraCafeApp {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        DataStore store = new FileStore(Path.of("data", "aurora-cafe.dat"));
        AppData data;
        MySqlConfig config = MySqlConfig.load(Path.of("config", "mysql.properties"));
        if (config.isEnabled()) {
            try {
                store = new MySqlStore(config);
                data = store.load();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null,
                        "Không thể kết nối MySQL nên ứng dụng sẽ tạm chạy bằng dữ liệu file cục bộ.\n\nChi tiết: " + ex.getMessage()
                                + "\n\nHãy kiểm tra:\n"
                                + "- MySQL Server đang chạy trong MySQL Workbench/Services.\n"
                                + "- config/mysql.properties đúng username/password/database.\n"
                                + "- Đã thêm mysql-connector-j-9.7.0.jar vào IntelliJ hoặc thư mục lib.",
                        "Cảnh báo kết nối MySQL", JOptionPane.WARNING_MESSAGE);
                store = new FileStore(Path.of("data", "aurora-cafe.dat"));
                data = store.load();
            }
        } else {
            data = store.load();
        }

        AuthService authService = new AuthService(data, store);
        CafeService cafeService = new CafeService(data, store, Path.of("exports", "invoices"));

        SwingUtilities.invokeLater(() -> new LoginFrame(authService,
                user -> new auroracafe.ui.MainFrame(authService, cafeService, user).setVisible(true)).setVisible(true));
    }
}
