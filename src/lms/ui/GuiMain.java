package lms.ui;

import javax.swing.SwingUtilities;
import lms.service.Library;
import lms.service.LibraryController;

public class GuiMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Library library = new Library();
            LibraryController controller = new LibraryController(library);
            MainFrame frame = new MainFrame(controller);
            frame.setVisible(true);
        });
    }
}