
package com.example.bookshelf;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import android.database.Cursor;
import android.widget.LinearLayout;
import android.view.View;
import android.widget.Button;

public class MainActivity extends AppCompatActivity {

    DatabaseHelper db;

    EditText etTitle, etAuthor, etYear, etSearch;
    CheckBox cbAvailable;

    Button btnAdd, btnUpdate, btnSearch, btnShowAll;

    TextView tvCount;
    int selectedBookId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize database
        db = new DatabaseHelper(this);

        // Connect XML components
        etTitle = findViewById(R.id.etTitle);
        etAuthor = findViewById(R.id.etAuthor);
        etYear = findViewById(R.id.etYear);
        etSearch = findViewById(R.id.etSearch);

        cbAvailable = findViewById(R.id.cbAvailable);

        btnAdd = findViewById(R.id.btnAdd);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnSearch = findViewById(R.id.btnSearch);
        btnShowAll = findViewById(R.id.btnShowAll);

        tvCount = findViewById(R.id.tvCount);

        // Add Book button
        btnAdd.setOnClickListener(v -> addBook());
        btnShowAll.setOnClickListener(v -> showAllBooks());

        btnSearch.setOnClickListener(v -> searchBooks());
        btnUpdate.setOnClickListener(v -> updateBook());

        // Display initial book count
        updateBookCount();
    }

    // Add book method
    private void addBook() {

        String title = etTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String yearText = etYear.getText().toString().trim();

        // Validate empty fields
        if (title.isEmpty() || author.isEmpty()
                || yearText.isEmpty()) {

            Toast.makeText(this,
                    "Please fill all fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int year;

        try {
            year = Integer.parseInt(yearText);
        } catch (NumberFormatException e) {
            Toast.makeText(this,
                    "Enter a valid year",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate publication year
        if (year < 1000 || year > 2026) {

            Toast.makeText(this,
                    "Year must be between 1000 and 2026",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        boolean available = cbAvailable.isChecked();

        // Save book in database
        boolean inserted = db.addBook(
                title, author, year, available);

        if (inserted) {

            Toast.makeText(this,
                    "Book added successfully",
                    Toast.LENGTH_SHORT).show();

            // Clear input fields
            etTitle.setText("");
            etAuthor.setText("");
            etYear.setText("");
            cbAvailable.setChecked(false);

            updateBookCount();

        } else {

            Toast.makeText(this,
                    "Failed to add book",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // Update total book count
    private void updateBookCount() {

        int count = db.getBookCount();

        tvCount.setText("Total Books: " + count);
    }

    private void showAllBooks() {

        Cursor cursor = db.getAllBooks();

        displayBooks(cursor);
    }

    private void searchBooks() {

        String searchTerm = etSearch.getText().toString().trim();

        if (searchTerm.isEmpty()) {
            Toast.makeText(this,
                    "Enter a book title to search",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Cursor cursor = db.searchBooks(searchTerm);

        displayBooks(cursor);
    }

    private void displayBooks(Cursor cursor) {

        LinearLayout bookList = findViewById(R.id.bookList);

        bookList.removeAllViews();

        if (cursor == null) {
            return;
        }

        if (cursor.getCount() == 0) {

            TextView emptyMessage = new TextView(this);
            emptyMessage.setText("No books found.");
            emptyMessage.setTextSize(16);
            emptyMessage.setPadding(10, 20, 10, 20);

            bookList.addView(emptyMessage);

            cursor.close();
            return;
        }

        while (cursor.moveToNext()) {

            int id = cursor.getInt(
                    cursor.getColumnIndexOrThrow("id"));

            String title = cursor.getString(
                    cursor.getColumnIndexOrThrow("title"));

            String author = cursor.getString(
                    cursor.getColumnIndexOrThrow("author"));

            int year = cursor.getInt(
                    cursor.getColumnIndexOrThrow("year_published"));

            int available = cursor.getInt(
                    cursor.getColumnIndexOrThrow("available"));

            String status = available == 1
                    ? "Available" : "Not Available";

            TextView book = new TextView(this);

            book.setText(
                    "ID: " + id +
                            "\nTitle: " + title +
                            "\nAuthor: " + author +
                            "\nYear Published: " + year +
                            "\nStatus: " + status
            );

            book.setTextSize(16);
            book.setPadding(15, 20, 15, 20);

            bookList.addView(book);

            LinearLayout buttonLayout = new LinearLayout(this);
            buttonLayout.setOrientation(LinearLayout.HORIZONTAL);

            Button editButton = new Button(this);
            editButton.setText("Edit");

            Button deleteButton = new Button(this);
            deleteButton.setText("Delete");

            buttonLayout.addView(editButton);
            buttonLayout.addView(deleteButton);

            bookList.addView(buttonLayout);

// Edit button functionality
            editButton.setOnClickListener(v -> {

                selectedBookId = id;

                etTitle.setText(title);
                etAuthor.setText(author);
                etYear.setText(String.valueOf(year));

                cbAvailable.setChecked(available == 1);

                Toast.makeText(this,
                        "Book selected for editing",
                        Toast.LENGTH_SHORT).show();
            });

// Delete button functionality
            deleteButton.setOnClickListener(v -> {

                new android.app.AlertDialog.Builder(this)
                        .setTitle("Delete Book")
                        .setMessage("Are you sure you want to delete " + title + "?")
                        .setPositiveButton("Yes", (dialog, which) -> {

                            boolean deleted = db.deleteBook(id);

                            if (deleted) {
                                Toast.makeText(this,
                                        "Book deleted successfully",
                                        Toast.LENGTH_SHORT).show();

                                updateBookCount();
                                showAllBooks();

                            } else {
                                Toast.makeText(this,
                                        "Failed to delete book",
                                        Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("No", null)
                        .show();
            });


            View divider = new View(this);
            divider.setBackgroundColor(0xFFAAAAAA);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, 2);

            bookList.addView(divider, params);
        }

        cursor.close();
    }

    private void updateBook() {

        if (selectedBookId == -1) {

            Toast.makeText(this,
                    "Please select a book to update",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        String title = etTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String yearText = etYear.getText().toString().trim();

        // Validate empty fields
        if (title.isEmpty() || author.isEmpty()
                || yearText.isEmpty()) {

            Toast.makeText(this,
                    "Please fill all fields",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        int year;

        try {
            year = Integer.parseInt(yearText);
        } catch (NumberFormatException e) {

            Toast.makeText(this,
                    "Enter a valid year",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        // Validate publication year
        if (year < 1000 || year > 2026) {

            Toast.makeText(this,
                    "Invalid publication year",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        boolean available = cbAvailable.isChecked();

        boolean updated = db.updateBook(
                selectedBookId,
                title,
                author,
                year,
                available
        );

        if (updated) {

            Toast.makeText(this,
                    "Book updated successfully",
                    Toast.LENGTH_SHORT).show();

            // Reset selection
            selectedBookId = -1;

            // Clear fields
            etTitle.setText("");
            etAuthor.setText("");
            etYear.setText("");
            cbAvailable.setChecked(false);

            updateBookCount();
            showAllBooks();

        } else {

            Toast.makeText(this,
                    "Failed to update book",
                    Toast.LENGTH_SHORT).show();
        }
    }

}
