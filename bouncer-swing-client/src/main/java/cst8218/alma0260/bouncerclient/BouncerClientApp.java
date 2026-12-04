/**
 * Java Swing desktop client for the Bouncer game (Assignment 2, the
 * group-of-3 component: "a JavaFX or Java Swing Client that can make
 * some sort of change to a bouncer").
 *
 * The window has:
 *   - top:    URL of the REST resource, user, password and a Load button
 *   - middle: a table with id, x, y, size and ySpeed of every Bouncer
 *   - right:  fields to edit the selected Bouncer and the buttons
 *             Save changes (PATCH), Create new (POST), Delete (DELETE)
 *   - bottom: a status line with the result (green) or error (red)
 *
 * It does not use GlassFish or the database directly: every action is an
 * HTTP request to the RESTful API (see BouncerRestClient), so the same
 * security rules apply as for Postman and the React page:
 * apiuser/api123 or admin/admin123 work, jsfuser gets 403, a wrong
 * password gets 401.
 *
 * Network calls run in a SwingWorker (a background thread), so the
 * window never freezes while waiting for the server.
 *
 * @author Sabit Naim
 */
package cst8218.alma0260.bouncerclient;

import cst8218.alma0260.bouncerclient.BouncerRestClient.RestException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.AbstractTableModel;

public class BouncerClientApp extends JFrame {

    private static final long serialVersionUID = 1L;

    // ---- connection fields (top) ----
    private final JTextField urlField = new JTextField(BouncerRestClient.DEFAULT_URL, 45);
    private final JTextField userField = new JTextField("apiuser", 8);
    private final JPasswordField passwordField = new JPasswordField("api123", 8);

    // ---- edit fields (right) ----
    private final JTextField idField = new JTextField(6);
    private final JTextField xField = new JTextField(6);
    private final JTextField yField = new JTextField(6);
    private final JTextField sizeField = new JTextField(6);
    private final JTextField ySpeedField = new JTextField(6);

    // ---- buttons ----
    private final JButton loadButton = new JButton("Load");
    private final JButton saveButton = new JButton("Save changes (PATCH)");
    private final JButton createButton = new JButton("Create new (POST)");
    private final JButton deleteButton = new JButton("Delete (DELETE)");
    private final JButton clearButton = new JButton("Clear fields");

    // ---- table and status line ----
    private final BouncerTableModel tableModel = new BouncerTableModel();
    private final JTable table = new JTable(tableModel);
    private final JLabel statusLabel = new JLabel("Press Load to read the Bouncers from the server.");

    /** Builds the window and connects the buttons to their actions. */
    public BouncerClientApp() {
        super("Bouncer Swing Client");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        add(buildConnectionPanel(), BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        // When the user selects a row, copy its values into the edit fields.
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedRow();
            }
        });
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setPreferredSize(new Dimension(430, 300));
        add(tableScroll, BorderLayout.CENTER);

        add(buildEditPanel(), BorderLayout.EAST);

        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 6, 8));
        add(statusLabel, BorderLayout.SOUTH);

        loadButton.addActionListener(e -> load(null, null));
        saveButton.addActionListener(e -> saveChanges());
        createButton.addActionListener(e -> createNew());
        deleteButton.addActionListener(e -> deleteSelected());
        clearButton.addActionListener(e -> {
            table.clearSelection();
            clearFields();
        });

        // The id comes from the server; the user cannot type it.
        idField.setEditable(false);
        pack();
        setLocationRelativeTo(null);
    }

    /** Top panel: URL, user, password and the Load button. */
    private JPanel buildConnectionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Server (REST API, Basic authentication)"));
        panel.add(new JLabel("URL:"));
        panel.add(urlField);
        panel.add(new JLabel("User:"));
        panel.add(userField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(loadButton);
        return panel;
    }

    /** Right panel: one label and field per value, then the buttons. */
    private JPanel buildEditPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Selected Bouncer"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 4, 3, 4);
        c.anchor = GridBagConstraints.WEST;
        String[] labels = {"Id:", "X (0-500):", "Y (0-500):", "Size (1-500):", "ySpeed (-100-100):"};
        JTextField[] fields = {idField, xField, yField, sizeField, ySpeedField};
        for (int i = 0; i < labels.length; i++) {
            c.gridx = 0;
            c.gridy = i;
            panel.add(new JLabel(labels[i]), c);
            c.gridx = 1;
            panel.add(fields[i], c);
        }
        c.gridx = 0;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        JButton[] buttons = {saveButton, createButton, deleteButton, clearButton};
        for (int i = 0; i < buttons.length; i++) {
            c.gridy = labels.length + i;
            panel.add(buttons[i], c);
        }
        return panel;
    }

    /** Makes a REST client from what is typed in the connection fields now. */
    private BouncerRestClient client() {
        return new BouncerRestClient(urlField.getText().trim(), userField.getText().trim(),
                new String(passwordField.getPassword()));
    }

    // ------------------------------------------------------------------
    // Actions
    // ------------------------------------------------------------------

    /**
     * GET all Bouncers and show them in the table.
     *
     * @param selectId   id of the row to select after loading, or null
     * @param doneMessage message to show when the table is loaded (the
     *                    result of the Save/Create/Delete that came before),
     *                    or null for the normal "Loaded ..." message
     */
    private void load(Long selectId, String doneMessage) {
        BouncerRestClient client = client();
        runInBackground("Loading...", client::findAll, bouncers -> {
            tableModel.setBouncers(bouncers);
            showOk(doneMessage != null ? doneMessage
                    : "Loaded " + bouncers.size() + " Bouncer(s) (GET 200).");
            selectRow(selectId);
        });
    }

    /**
     * PATCH the selected Bouncer. Only the fields that the user changed
     * are sent, so a value the server changes by itself (y and ySpeed
     * move every second) is not overwritten with an old value.
     */
    private void saveChanges() {
        BouncerData selected = selectedBouncer();
        if (selected == null) {
            showError("Select a Bouncer in the table first.");
            return;
        }
        BouncerData typed;
        try {
            typed = readFields();
        } catch (NumberFormatException e) {
            showError(e.getMessage());
            return;
        }
        // Keep only the values that are different from the loaded row.
        BouncerData changes = new BouncerData(null,
                changed(typed.getX(), selected.getX()),
                changed(typed.getY(), selected.getY()),
                changed(typed.getSize(), selected.getSize()),
                changed(typed.getySpeed(), selected.getySpeed()));
        if (changes.toJson().isEmpty()) {
            showError("Nothing was changed. Change a value first.");
            return;
        }
        long id = selected.getId();
        BouncerRestClient client = client();
        runInBackground("Saving...", () -> {
            client.patch(id, changes);
            return null;
        }, ignored -> load(id, "Bouncer " + id + " saved (PATCH 200): " + changes.toJson()));
    }

    /** POST a new Bouncer with the values in the fields. */
    private void createNew() {
        BouncerData typed;
        try {
            typed = readFields();
        } catch (NumberFormatException e) {
            showError(e.getMessage());
            return;
        }
        BouncerRestClient client = client();
        runInBackground("Creating...", () -> client.create(typed),
                newId -> load(newId, "New Bouncer created with id " + newId + " (POST 201)."));
    }

    /** DELETE the selected Bouncer. */
    private void deleteSelected() {
        BouncerData selected = selectedBouncer();
        if (selected == null) {
            showError("Select a Bouncer in the table first.");
            return;
        }
        long id = selected.getId();
        BouncerRestClient client = client();
        runInBackground("Deleting...", () -> {
            client.delete(id);
            return null;
        }, ignored -> {
            clearFields();
            load(null, "Bouncer " + id + " deleted (DELETE 204).");
        });
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /** A REST call that returns a value or throws a RestException. */
    private interface RestCall<T> {
        T call() throws RestException;
    }

    /** What to do with the result on the Swing thread when the call worked. */
    private interface OnSuccess<T> {
        void accept(T result);
    }

    /**
     * Runs a REST call on a background thread (SwingWorker), then shows
     * the result or the error on the Swing thread. The buttons are
     * disabled while the call runs, so the user cannot send it twice.
     */
    private <T> void runInBackground(String message, RestCall<T> call, OnSuccess<T> onSuccess) {
        setButtonsEnabled(false);
        statusLabel.setForeground(Color.DARK_GRAY);
        statusLabel.setText(message);
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return call.call();
            }

            @Override
            protected void done() {
                setButtonsEnabled(true);
                try {
                    onSuccess.accept(get());
                } catch (ExecutionException e) {
                    showError(e.getCause().getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    /** @return the new value if it is different from the old one, else null */
    private static Integer changed(Integer typed, Integer old) {
        return (typed != null && !typed.equals(old)) ? typed : null;
    }

    /**
     * Reads the 4 edit fields. An empty field becomes null.
     *
     * @throws NumberFormatException with a clear message if a field is not a whole number
     */
    private BouncerData readFields() {
        return new BouncerData(null, readInt(xField, "x"), readInt(yField, "y"),
                readInt(sizeField, "size"), readInt(ySpeedField, "ySpeed"));
    }

    private static Integer readInt(JTextField field, String name) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(text);
        } catch (NumberFormatException e) {
            throw new NumberFormatException(name + " must be a whole number, not \"" + text + "\"");
        }
    }

    /** @return the Bouncer of the selected table row, or null */
    private BouncerData selectedBouncer() {
        int row = table.getSelectedRow();
        return row < 0 ? null : tableModel.getBouncer(table.convertRowIndexToModel(row));
    }

    /** Copies the selected row into the edit fields. */
    private void showSelectedRow() {
        BouncerData b = selectedBouncer();
        if (b == null) {
            return;
        }
        idField.setText(text(b.getId()));
        xField.setText(text(b.getX()));
        yField.setText(text(b.getY()));
        sizeField.setText(text(b.getSize()));
        ySpeedField.setText(text(b.getySpeed()));
    }

    /** Selects the table row with this id (after a reload). */
    private void selectRow(Long id) {
        if (id == null) {
            return;
        }
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            if (id.equals(tableModel.getBouncer(row).getId())) {
                int viewRow = table.convertRowIndexToView(row);
                table.setRowSelectionInterval(viewRow, viewRow);
                return;
            }
        }
    }

    private void clearFields() {
        for (JTextField f : new JTextField[]{idField, xField, yField, sizeField, ySpeedField}) {
            f.setText("");
        }
    }

    private static String text(Object value) {
        return value == null ? "" : value.toString();
    }

    private void setButtonsEnabled(boolean enabled) {
        for (JButton b : new JButton[]{loadButton, saveButton, createButton, deleteButton}) {
            b.setEnabled(enabled);
        }
    }

    private void showOk(String message) {
        statusLabel.setForeground(new Color(0, 128, 0));
        statusLabel.setText(message);
    }

    private void showError(String message) {
        statusLabel.setForeground(Color.RED);
        statusLabel.setText("Error: " + message);
    }

    /** Table model: one row per Bouncer, columns id, x, y, size, ySpeed. */
    private static class BouncerTableModel extends AbstractTableModel {

        private static final long serialVersionUID = 1L;
        private static final String[] COLUMNS = {"Id", "X", "Y", "Size", "ySpeed"};
        private List<BouncerData> bouncers = new ArrayList<>();

        void setBouncers(List<BouncerData> bouncers) {
            this.bouncers = new ArrayList<>(bouncers);
            fireTableDataChanged();
        }

        BouncerData getBouncer(int row) {
            return bouncers.get(row);
        }

        @Override
        public int getRowCount() {
            return bouncers.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Object getValueAt(int row, int column) {
            BouncerData b = bouncers.get(row);
            switch (column) {
                case 0:
                    return b.getId();
                case 1:
                    return b.getX();
                case 2:
                    return b.getY();
                case 3:
                    return b.getSize();
                default:
                    return b.getySpeed();
            }
        }
    }

    /** Starts the program: the window is built on the Swing thread. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BouncerClientApp().setVisible(true));
    }
}
