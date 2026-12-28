package lms.ui;

import lms.model.Member;
import lms.service.Library;
import lms.service.LibraryController;

import javax.swing.SwingUtilities;

public class GuiMain {
    public static void main(String[] args) {
        Library library = new Library();
        library.addMember(new Member("M001", "Nadeesha Perera", 3));

        SwingUtilities.invokeLater(() -> {
            LibraryController controller = new LibraryController(library);
            MainFrame frame = new MainFrame(controller);
            frame.setVisible(true);
        });
    }
}