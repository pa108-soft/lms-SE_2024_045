package lms.service;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;
import lms.model.Member;

import java.util.List;

public class LibraryController {
    private final Library library;

    public LibraryController(Library library) {
        this.library = library;
    }

    public void addItem(String type, String id, String title, String detail) {
        String cleanId = id == null ? "" : id.trim();
        String cleanTitle = title == null ? "" : title.trim();
        String cleanDetail = detail == null ? "" : detail.trim();

        if (cleanId.isEmpty() || cleanTitle.isEmpty()) {
            throw new IllegalArgumentException("ID and Title are required.");
        }
        if (library.hasItem(cleanId)) {
            throw new IllegalArgumentException("Duplicate item ID: " + cleanId);
        }

        LibraryItem item;
        switch (type) {
            case "Book" -> item = new Book(cleanId, cleanTitle, cleanDetail);
            case "DVD" -> {
                int minutes = parseWholeNumber(cleanDetail);
                item = new DVD(cleanId, cleanTitle, minutes);
            }
            case "Magazine" -> {
                int issue = parseWholeNumber(cleanDetail);
                item = new Magazine(cleanId, cleanTitle, issue);
            }
            default -> throw new IllegalArgumentException("Unknown item type: " + type);
        }

        library.addItem(item);
    }

    public void borrow(String itemId, String memberId)
            throws ItemNotAvailableException, MemberNotFoundException {
        library.borrowItem(itemId, memberId);
    }

    public void giveBack(String itemId) throws ItemNotAvailableException {
        library.returnItem(itemId);
    }

    public List<LibraryItem> getItems() {
        return library.getItems();
    }

    public List<Member> getMembers() {
        return library.getMembers();
    }

    private int parseWholeNumber(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Duration must be a whole number");
        }
    }
}
