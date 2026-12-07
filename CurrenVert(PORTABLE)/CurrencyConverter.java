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

   // private attributes for encapsulation...
   private String[] currencyCodes;   // currency name
   private double[] rates;           // currency rate
   private double amount;            // userinput amount
   private int sourceIndex;          // index... lowk just qol.. THANKS CYN!

   // Cyn told me this is the default constructor... i already told her that i know what a constructor is
   public CurrencyConverter() {
      this(DEFAULT_CODES, DEFAULT_RATES);
   }

   // when your constructor is overloaded so she lowk touch your fountain
   public CurrencyConverter(String[] currencyCodes, double[] rates) {
      if (currencyCodes.length != rates.length) {
         throw new IllegalArgumentException("Each currency needs exactly one rate.");
      }
      this.currencyCodes = currencyCodes.clone();
      this.rates = rates.clone();
      this.amount = 0.0;
      this.sourceIndex = -1;   // -1 means "no currency selected yet", so like, select a currency rn
   }

   // this entire section is about the getters and setters, so yeah.. .self-explanatory

   public double getAmount() {
      return amount;
   }

   // if you have negative money i feel so sorry for you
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

   // this code lets you change the rates even if the program runs... havent tried this tho so idk if it works
   // also rate must be greater than zero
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
