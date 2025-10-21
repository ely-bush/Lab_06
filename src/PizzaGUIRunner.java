public class PizzaGUIRunner {
    public static void main(String[] args) {
        // Run GUI in Event Dispatch Thread (best practice)
        javax.swing.SwingUtilities.invokeLater(() -> {
            new PizzaGUIFrame();
        });
    }
}
