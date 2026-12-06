/**
 * CurrencyConverter.java
 * ---------------------------------------------------------------
 * MAIN LOGIC CLASS for CurrenVert.
 *
 * Holds the list of supported currencies and their exchange rates,
 * and performs every calculation. It has no Swing code at all,
 * which keeps the logic separate from the GUI (encapsulation).
 *
 * HOW THE RATES WORK
 *   Every rate is measured against ONE base currency.
 *   rate = "how many units of this currency equal 1 unit of the base".
 *   Example (if the base is USD): USD = 1.0, PHP = 58.00, HKD = 7.80
 *
 *   Because all rates share the same base, any currency can be
 *   converted to any other currency AND back again (vice-versa):
 *       result = amount / rate[from] * rate[to]
 * ---------------------------------------------------------------
 */
public class CurrencyConverter {

   // hey remember to fill this in, if you did, ignore this comment.
   
   private static final String[] DEFAULT_CODES = {
      "PHP",   // PHILIPPINE PESO  (base currency)
      "USD",   // UNITED STATES YAPDOLLA
      "CAD",   // MAPLE LEAF SYRUP COUNTRY
      "GBP",   // BRI'ISH POUND
      "JPY"    // THAT ONE COUNTRY THAT GOT NUKED TWICE AND DECIDED TO SWTICH TO ART AND TECH
   };

   private static final double[] DEFAULT_RATES = {
      1.0,      	// WE ARE SOOOOOOOOOOOOOOO SCREWED
      64.06,     	// FOURTH AMENDMENT COUNTRY
      44.98,      	// HAVE YOU SEEN SYRUP PRICES THESE DAYS?
      83.19,      	// BRI'ISH POUND CONV
      0.40       	// GODZILLA'S CONVERSION RATE IF HE HAD MONEY
   };
   // =========================================================

   // ---------- Private attributes (Encapsulation) ----------
   private String[] currencyCodes;   // names/codes of the currencies
   private double[] rates;           // rate of each currency vs. the base
   private double amount;            // amount entered by the user
   private int sourceIndex;          // index of the user's currency

   /**
    * Default constructor: loads the 5 currencies defined above.
    */
   public CurrencyConverter() {
      this(DEFAULT_CODES, DEFAULT_RATES);
   }

   /**
    * Overloaded constructor: lets you pass in your own currency list.
    * Initializes all object attributes.
    */
   public CurrencyConverter(String[] currencyCodes, double[] rates) {
      if (currencyCodes.length != rates.length) {
         throw new IllegalArgumentException("Each currency needs exactly one rate.");
      }
      this.currencyCodes = currencyCodes.clone();
      this.rates = rates.clone();
      this.amount = 0.0;
      this.sourceIndex = -1;   // -1 means "no currency selected yet"
   }

   // ===================== Getters & Setters =====================

   public double getAmount() {
      return amount;
   }

   /** Rejects negative amounts so the object never holds invalid data. */
   public void setAmount(double amount) {
      if (amount < 0) {
         throw new IllegalArgumentException("Amount cannot be negative.");
      }
      this.amount = amount;
   }

   public int getSourceIndex() {
      return sourceIndex;
   }

   public void setSourceIndex(int sourceIndex) {
      checkIndex(sourceIndex);
      this.sourceIndex = sourceIndex;
   }

   public int getCurrencyCount() {
      return currencyCodes.length;
   }

   public String getCurrencyCode(int index) {
      checkIndex(index);
      return currencyCodes[index];
   }

   /** Lets you change a rate while the program runs (e.g. updated rates). */
   public void setRate(int index, double rate) {
      checkIndex(index);
      if (rate <= 0) {
         throw new IllegalArgumentException("Rate must be greater than zero.");
      }
      rates[index] = rate;
   }

   // ===================== Processing Methods =====================

   /**
    * Returns how many units of "to" you get for 1 unit of "from".
    * This is the "CR" (conversion rate) column in the storyboard.
    */
   public double getConversionRate(int from, int to) {
      checkIndex(from);
      checkIndex(to);
      return rates[from] / rates[to];
   }

   /**
    * CORE CALCULATION: converts the stored amount from the selected
    * source currency into the target currency.
    * Swapping source and target gives the reverse (vice-versa) conversion.
    */
   public double convertTo(int targetIndex) {
      if (sourceIndex == -1) {
         throw new IllegalStateException("No source currency selected.");
      }
      return amount * getConversionRate(sourceIndex, targetIndex);
   }

   /** Helper that guards every method from invalid currency indexes. */
   private void checkIndex(int index) {
      if (index < 0 || index >= currencyCodes.length) {
         throw new IndexOutOfBoundsException("Invalid currency index: " + index);
      }
   }
}
