import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * CurrenVertGUI.java
 * ---------------------------------------------------------------
 * GUI CLASS for CurrenVert: A Java-Based Currency Converter.
 *
 * Follows the storyboard:
 *   Figure 1  - Menu Screen (title, subtitle, "Convert!" button, version)
 *   Figure 2  - Conversion Screen (input field, "Your Currency" choices,
 *               "Conversion Rates" list)
 *   Figure 3a - Successful Conversion (Currency -> Rate -> Converted Value)
 *   Figure 3b - Unsuccessful Conversion ("ERROR:" + input error reason)
 *
 * Both screens live in ONE JFrame and are swapped using a CardLayout.
 * All calculations are delegated to the CurrencyConverter object.
 * ---------------------------------------------------------------
 */
public class CurrenVertGUI extends JFrame {

   private static final String VERSION = "Version 1.6";
   private static final String MENU_CARD = "MENU";
   private static final String CONVERT_CARD = "CONVERT";

   // ---------- Logic object (Object creation) ----------
   private final CurrencyConverter converter;

   // ---------- Screen switching ----------
   private final CardLayout cardLayout = new CardLayout();
   private final JPanel cardPanel = new JPanel(cardLayout);

   // ---------- Conversion screen components ----------
   private JTextField amountField;          // INPUT TEXT FIELD
   private JCheckBox[] sourceBoxes;         // "Your Currency:" choices
   private ButtonGroup sourceGroup;         // allows only ONE source currency
   private JCheckBox[] targetBoxes;         // "Conversion Rates:" choices
   private JTextField[] rateFields;         // CR column (read-only)
   private JTextField[] resultFields;       // Converted Value column (read-only)
   private JLabel errorLabel;               // "ERROR: input error reason"

   public CurrenVertGUI() {
      super("CurrenVert");
      converter = new CurrencyConverter();   // instantiate the logic class
   
      // Closing the window with the X also asks for confirmation
      setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
      addWindowListener(
         new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
               confirmExit();
            }
         });
   
      // Add both screens to the card panel
      cardPanel.add(buildMenuScreen(), MENU_CARD);
      cardPanel.add(buildConversionScreen(), CONVERT_CARD);
      add(cardPanel);
   
      setSize(780, 460);
      setMinimumSize(new Dimension(700, 420));
      setLocationRelativeTo(null);   // center on screen
   }

   // =================================================================
   //  FIGURE 1: MENU SCREEN
   // =================================================================
   private JPanel buildMenuScreen() {
      JPanel screen = new JPanel(new BorderLayout());
      screen.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
   
      JPanel center = new JPanel();
      center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
   
      JLabel titleLabel = new JLabel("CurrenVert");
      titleLabel.setFont(new Font("SansSerif", Font.BOLD, 48));
   
      JLabel subtitleLabel = new JLabel("A Java-Based Currency Converter");
      subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
   
      JButton startButton = new JButton("Convert!");
      startButton.setFont(new Font("SansSerif", Font.BOLD, 16));
      // Event handling: go to the Conversion Screen
      startButton.addActionListener(e -> cardLayout.show(cardPanel, CONVERT_CARD));
   
      for (JComponent c : new JComponent[]{titleLabel, subtitleLabel, startButton}) {
         c.setAlignmentX(Component.CENTER_ALIGNMENT);
      }
   
      center.add(Box.createVerticalGlue());
      center.add(titleLabel);
      center.add(Box.createVerticalStrut(8));
      center.add(subtitleLabel);
      center.add(Box.createVerticalStrut(30));
      center.add(startButton);
      center.add(Box.createVerticalGlue());
   
      // Version number in the bottom-right corner
      JLabel versionLabel = new JLabel(VERSION, SwingConstants.RIGHT);
      versionLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
   
      screen.add(center, BorderLayout.CENTER);
      screen.add(versionLabel, BorderLayout.SOUTH);
      return screen;
   }

   // =================================================================
   //  FIGURE 2: CONVERSION SCREEN
   // =================================================================
   private JPanel buildConversionScreen() {
      JPanel screen = new JPanel(new BorderLayout(15, 10));
      screen.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
   
      screen.add(buildInputPanel(), BorderLayout.WEST);
      screen.add(buildRatesPanel(), BorderLayout.CENTER);
      screen.add(buildButtonPanel(), BorderLayout.SOUTH);
      return screen;
   }

   /** Left side: amount input + "Your Currency:" list. */
   private JPanel buildInputPanel() {
      int count = converter.getCurrencyCount();
   
      JPanel panel = new JPanel();
      panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
   
      JLabel amountLabel = new JLabel("Enter Amount:");
      amountField = new JTextField(12);
      amountField.setMaximumSize(new Dimension(220, 28));
      amountField.addActionListener(e -> processConversion()); // Enter key converts
   
      JLabel yourCurrencyLabel = new JLabel("Your Currency:");
      yourCurrencyLabel.setFont(yourCurrencyLabel.getFont().deriveFont(Font.BOLD));
   
      addLeft(panel, amountLabel);
      addLeft(panel, amountField);
      panel.add(Box.createVerticalStrut(15));
      addLeft(panel, yourCurrencyLabel);
   
      // One checkbox per currency. The ButtonGroup makes them act
      // like a single choice, since you can only convert FROM one currency.
      sourceBoxes = new JCheckBox[count];
      sourceGroup = new ButtonGroup();
      for (int i = 0; i < count; i++) {
         sourceBoxes[i] = new JCheckBox(converter.getCurrencyCode(i));
         sourceBoxes[i].addActionListener(e -> updateTargetAvailability());
         sourceGroup.add(sourceBoxes[i]);
         addLeft(panel, sourceBoxes[i]);
      }
      return panel;
   }

   /** Right side: "Conversion Rates:" Currency -> CR -> Converted Value. */
   private JPanel buildRatesPanel() {
      int count = converter.getCurrencyCount();
   
      JPanel panel = new JPanel(new GridBagLayout());
      GridBagConstraints gc = new GridBagConstraints();
      gc.insets = new Insets(4, 6, 4, 6);
      gc.anchor = GridBagConstraints.WEST;
      gc.fill = GridBagConstraints.HORIZONTAL;
   
      JLabel ratesLabel = new JLabel("Conversion Rates:");
      ratesLabel.setFont(ratesLabel.getFont().deriveFont(Font.BOLD));
      gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 3;
      panel.add(ratesLabel, gc);
   
      // Column headers
      gc.gridwidth = 1; gc.gridy = 1;
      gc.gridx = 0; panel.add(new JLabel("Currency"), gc);
      gc.gridx = 1; panel.add(new JLabel("Rate (CR)"), gc);
      gc.gridx = 2; panel.add(new JLabel("Converted Value"), gc);
   
      // One row per target currency
      targetBoxes = new JCheckBox[count];
      rateFields = new JTextField[count];
      resultFields = new JTextField[count];
      for (int i = 0; i < count; i++) {
         targetBoxes[i] = new JCheckBox(converter.getCurrencyCode(i) + " \u2192");
         rateFields[i] = createOutputField(9);
         resultFields[i] = createOutputField(13);
      
         gc.gridy = i + 2;
         gc.gridx = 0; gc.weightx = 0; panel.add(targetBoxes[i], gc);
         gc.gridx = 1; gc.weightx = 0.4; panel.add(rateFields[i], gc);
         gc.gridx = 2; gc.weightx = 0.6; panel.add(resultFields[i], gc);
      }
   
      // FIGURE 3b: error area shown inside the screen
      errorLabel = new JLabel(" ");
      errorLabel.setForeground(new Color(190, 30, 30));
      gc.gridx = 0; gc.gridy = count + 2; gc.gridwidth = 3;
      panel.add(errorLabel, gc);
   
      // Push everything to the top
      gc.gridy = count + 3; gc.weighty = 1;
      panel.add(Box.createGlue(), gc);
      return panel;
   }

   /** Bottom: the required Process, Clear and Exit buttons (+ Back to menu). */
   private JPanel buildButtonPanel() {
      JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
   
      JButton backButton = new JButton("Back to Menu");
      JButton convertButton = new JButton("Convert");   // Process / Calculate
      JButton clearButton = new JButton("Clear");       // Clear / Reset
      JButton exitButton = new JButton("Exit");         // Exit with confirmation
   
      // ---------- Button event handling ----------
      backButton.addActionListener(e -> cardLayout.show(cardPanel, MENU_CARD));
      convertButton.addActionListener(e -> processConversion());
      clearButton.addActionListener(e -> clearAll());
      exitButton.addActionListener(e -> confirmExit());
   
      panel.add(backButton);
      panel.add(convertButton);
      panel.add(clearButton);
      panel.add(exitButton);
      return panel;
   }

   // =================================================================
   //  PROCESS / CALCULATE  (Figures 3a and 3b)
   // =================================================================
   private void processConversion() {
      String input = amountField.getText().trim();
   
      // ---------- Input validation ----------
      if (input.isEmpty()) {
         showError("Please enter an amount to convert.");
         return;
      }
   
      double amount;
      try {
         amount = Double.parseDouble(input);
      } catch (NumberFormatException ex) {
         showError("\"" + input + "\" is not a valid number.");
         return;
      }
      if (Double.isNaN(amount) || Double.isInfinite(amount)) {
         showError("Please enter a real, finite number.");
         return;
      }
      if (amount < 0) {
         showError("Amount cannot be negative.");
         return;
      }
   
      int source = getSelectedSource();
      if (source == -1) {
         showError("Please select your currency.");
         return;
      }
   
      boolean anyTarget = false;
      for (JCheckBox box : targetBoxes) {
         if (box.isSelected() && box.isEnabled()) {
            anyTarget = true;
            break;
         }
      }
      if (!anyTarget) {
         showError("Please select at least one currency to convert to.");
         return;
      }
   
      // ---------- Pass the input to the logic object ----------
      converter.setAmount(amount);
      converter.setSourceIndex(source);
   
      // ---------- Display results (Figure 3a) ----------
      clearResults();
      for (int i = 0; i < targetBoxes.length; i++) {
         if (targetBoxes[i].isSelected() && targetBoxes[i].isEnabled()) {
            rateFields[i].setText(String.format("%,.3f", converter.getConversionRate(source, i)));
            resultFields[i].setText(String.format("%,.2f %s",
                   converter.convertTo(i), converter.getCurrencyCode(i)));
         }
      }
      errorLabel.setText(" ");
   
      JOptionPane.showMessageDialog(this,
             String.format("Converted %,.2f %s successfully.", amount, converter.getCurrencyCode(source)),
             "Conversion Successful", JOptionPane.INFORMATION_MESSAGE);
   }

   /** Shows the error both on screen (Figure 3b) and in a JOptionPane. */
   private void showError(String reason) {
      clearResults();
      errorLabel.setText("ERROR: " + reason);
      JOptionPane.showMessageDialog(this, reason, "Input Error", JOptionPane.ERROR_MESSAGE);
   }

   // =================================================================
   //  CLEAR / RESET
   // =================================================================
   private void clearAll() {
      amountField.setText("");
      sourceGroup.clearSelection();
      for (JCheckBox box : targetBoxes) {
         box.setSelected(false);
         box.setEnabled(true);
      }
      clearResults();
      errorLabel.setText(" ");
      amountField.requestFocusInWindow();
   }

   private void clearResults() {
      for (int i = 0; i < rateFields.length; i++) {
         rateFields[i].setText("");
         resultFields[i].setText("");
      }
   }

   // =================================================================
   //  EXIT (with confirmation dialog)
   // =================================================================
   private void confirmExit() {
      int choice = JOptionPane.showConfirmDialog(this,
             "Are you sure you want to exit CurrenVert?",
             "Confirm Exit", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
      if (choice == JOptionPane.YES_OPTION) {
         dispose();
         System.exit(0);
      }
   }

   // =================================================================
   //  HELPERS
   // =================================================================

   /** Returns the index of the selected "Your Currency", or -1 if none. */
   private int getSelectedSource() {
      for (int i = 0; i < sourceBoxes.length; i++) {
         if (sourceBoxes[i].isSelected()) {
            return i;
         }
      }
      return -1;
   }

   /**
    * Disables the target that matches the source currency
    * (converting USD to USD is pointless). Picking a different
    * source re-enables it, which is how vice-versa conversion works:
    * select A as source and B as target, then swap them.
    */
   private void updateTargetAvailability() {
      int source = getSelectedSource();
      for (int i = 0; i < targetBoxes.length; i++) {
         boolean isSource = (i == source);
         targetBoxes[i].setEnabled(!isSource);
         if (isSource) {
            targetBoxes[i].setSelected(false);
            rateFields[i].setText("");
            resultFields[i].setText("");
         }
      }
   }

   /** Read-only text field used to display results. */
   private JTextField createOutputField(int columns) {
      JTextField field = new JTextField(columns);
      field.setEditable(false);
      field.setFocusable(false);
      return field;
   }

   private void addLeft(JPanel panel, JComponent comp) {
      comp.setAlignmentX(Component.LEFT_ALIGNMENT);
      panel.add(comp);
   }

   // =================================================================
   //  PROGRAM ENTRY POINT
   // =================================================================
   public static void main(String[] args) {
      // Swing components should be created on the Event Dispatch Thread
      SwingUtilities.invokeLater(() -> new CurrenVertGUI().setVisible(true));
   }
}
