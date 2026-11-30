import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.io.File;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * View-layer window shown while the player is riding. Knows nothing about
 * the model; it is told only whether the player is riding. Each time the
 * window opens it shows the next GIF in the list, in order, wrapping back
 * to the first after the last.
 *
 * @author CoasterQ team
 * @version 2026.11.29
 */
public class RidingWindow
{
    private static final String TITLE = "Now riding";

    private final String[] gifPaths;

    // Only touched on the calling thread.
    private int nextGif;
    private boolean showing;

    // Only touched on the Swing event thread.
    private JFrame frame;

    /**
     * Creates a riding window that is not yet visible.
     *
     * @param gifPaths paths of the animated GIFs, shown in this order
     * @throws IllegalArgumentException if no paths are given
     */
    public RidingWindow(String... gifPaths)
    {
        if (gifPaths == null || gifPaths.length == 0)
        {
            throw new IllegalArgumentException("At least one GIF is required.");
        }

        this.gifPaths = gifPaths.clone();
        nextGif = 0;
    }


    /**
     * Opens or closes the window only when the riding state changes, so
     * repeated displays while riding do not reopen a window the player
     * closed.
     *
     * @param riding true if the player is currently riding
     */
    public void update(boolean riding)
    {
        if (riding && !showing)
        {
            showing = true;
            open();
        }
        else if (!riding && showing)
        {
            close();
        }
    }


    /**
     * Closes the window if it is open.
     */
    public void close()
    {
        showing = false;

        SwingUtilities.invokeLater(() ->
        {
            if (frame != null)
            {
                frame.dispose();
                frame = null;
            }
        });
    }


    private void open()
    {
        if (GraphicsEnvironment.isHeadless())
        {
            return;
        }

        // Pick this window's GIF now, on the calling thread, then advance
        // so the next window uses the following one.
        final String gifPath = gifPaths[nextGif];
        nextGif = (nextGif + 1) % gifPaths.length;

        SwingUtilities.invokeLater(() ->
        {
            if (frame != null)
            {
                frame.dispose();
            }

            JFrame newFrame = new JFrame(TITLE);
            newFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            File gif = new File(gifPath);
            JLabel label;

            if (gif.isFile())
            {
                label = new JLabel(new ImageIcon(gif.getPath()));
            }
            else
            {
                label = new JLabel("Now riding! (add " + gifPath
                    + " to show the animation)", SwingConstants.CENTER);
                label.setPreferredSize(new Dimension(360, 200));
            }

            newFrame.add(label);
            newFrame.pack();
            newFrame.setLocationRelativeTo(null);
            newFrame.setVisible(true);
            frame = newFrame;
        });
    }
}