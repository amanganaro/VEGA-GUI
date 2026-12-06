package insilico.vega.gui;
import javax.swing.*;
import java.awt.*;

public class FrameLoading extends JFrame {

    /** Height of the message label: two lines of the 12 pt font, so that a long message is not cut. */
    private static final int MESSAGE_HEIGHT = 36;

    /**
     * Width at which the message wraps, as a CSS width for the HTML of the label. Swing renders a CSS pixel larger
     * than a screen pixel: 330 fills the 454 px of the label without cutting the text (checked by rendering it).
     */
    private static final int MESSAGE_WRAP_WIDTH = 330;

    private JLabel jLabel1;
    private JLabel jLabel2;
    private String mainMessage;

    public FrameLoading(String mainMessage) {
        this.mainMessage = mainMessage;
        initComponents();
    }

    private void initComponents() {

        jLabel1 = new JLabel();
        jLabel2 = new JLabel();

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(191, 225, 255));
        setCursor(new java.awt.Cursor(java.awt.Cursor.WAIT_CURSOR));
        setUndecorated(true);


        jLabel1.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel1.setIcon(new ImageIcon(getClass().getResource("/icons/vega_logo_small.png"))); // NOI18N
        jLabel1.setCursor(new java.awt.Cursor(java.awt.Cursor.WAIT_CURSOR));

        jLabel2.setFont(new java.awt.Font("Calibri", 0, 12)); // NOI18N
        jLabel2.setText(wrap(mainMessage));
        jLabel2.setVerticalAlignment(SwingConstants.TOP);
        jLabel2.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel2.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        GroupLayout layout = new GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                                        .addGroup(layout.createSequentialGroup()
                                                .addGap(6, 6, 6)
                                                .addComponent(jLabel2, GroupLayout.PREFERRED_SIZE, 454, GroupLayout.PREFERRED_SIZE)
                                                .addContainerGap(GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                        .addGroup(layout.createSequentialGroup()
                                                .addComponent(jLabel1, GroupLayout.DEFAULT_SIZE, 466, Short.MAX_VALUE)
                                                .addContainerGap())))
        );
        layout.setVerticalGroup(
                layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jLabel1, GroupLayout.PREFERRED_SIZE, 53, GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel2, GroupLayout.PREFERRED_SIZE, MESSAGE_HEIGHT, GroupLayout.PREFERRED_SIZE)
                                .addContainerGap(14, Short.MAX_VALUE))
        );

        pack();

        Dimension dim = Toolkit.getDefaultToolkit().getScreenSize();
        int w = getSize().width;
        int h = getSize().height;
        int x = (dim.width-w)/2;
        int y = (dim.height-h)/2;
        setLocation(x, y);
    }

    /**
     * Shows a message under the logo. It can be called from any thread: the messages come from the thread that
     * loads the models, and Swing components may be changed only on the event dispatch thread.
     *
     * @param text the message; a long one wraps onto a second line
     */
    public void setLabelText(String text) {
        String wrapped = wrap(text);
        if (SwingUtilities.isEventDispatchThread()) {
            jLabel2.setText(wrapped);
        } else {
            SwingUtilities.invokeLater(() -> jLabel2.setText(wrapped));
        }
    }

    /**
     * @return the message as HTML of fixed width, so that the label wraps it instead of cutting it; the text is
     * escaped, since messages can hold paths and names
     */
    private static String wrap(String text) {
        String safe = text == null ? "" : text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
        return "<html><body style='width:" + MESSAGE_WRAP_WIDTH + "px'><div align='center'>" + safe
                + "</div></body></html>";
    }

    public JLabel getLabel() {
        return jLabel2;
    }

}
