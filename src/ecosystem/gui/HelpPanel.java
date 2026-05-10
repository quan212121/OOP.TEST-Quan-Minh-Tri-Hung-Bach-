package ecosystem.gui;

import javax.swing.BorderFactory;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;

public class HelpPanel extends JScrollPane {
    public HelpPanel() {
        JTextArea text = new JTextArea();
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        text.setText(
                "Ecosystem Simulator\n\n" +
                "- Start: chạy mô phỏng với cấu hình.\n" +
                "- Trong mô phỏng: Pause/Resume để dừng/chạy.\n" +
                "- Plants/Herbivores/Carnivores hiển thị bằng màu khác nhau.\n"
        );
        setViewportView(text);
        setLayout(new BorderLayout());
    }
}
