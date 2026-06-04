package client.ui;

/**
 * Renders a console progress bar for file transfers.
 */
public class ProgressBar {

    private static final int BAR_WIDTH = 40;
    private final String label;

    public ProgressBar(String label) {
        this.label = label;
    }

    /**
     * Prints the progress bar at the current percentage.
     * Uses carriage return to overwrite the same line.
     *
     * @param percentage value from 0 to 100
     */
    public void update(int percentage) {
        int filled  = (int) (BAR_WIDTH * percentage / 100.0);
        int empty   = BAR_WIDTH - filled;

        StringBuilder bar = new StringBuilder();
        bar.append("\r").append(label).append(" [");

        for (int i = 0; i < filled; i++) bar.append("█");
        for (int i = 0; i < empty;  i++) bar.append("░");

        bar.append("] ").append(percentage).append("%");

        System.out.print(bar);

        if (percentage >= 100) {
            System.out.println();
        }
    }

    /**
     * Convenience method to compute and display progress
     * given bytes transferred and total size.
     *
     * @param bytesTransferred bytes sent or received so far
     * @param totalBytes       total file size in bytes
     */
    public void update(long bytesTransferred, long totalBytes) {
        if (totalBytes <= 0) return;
        int percentage = (int) (bytesTransferred * 100 / totalBytes);
        update(Math.min(percentage, 100));
    }
}