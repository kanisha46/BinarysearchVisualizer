import java.awt.*;
import java.awt.event.*;
import java.util.Arrays;
import javax.swing.*;//for timer and animation

public class BinarySearch extends Frame 
{

    private final Color HEADER_COLOR = new Color(70, 130, 180);
    private final Color BUTTON_COLOR = new Color(100, 149, 237);
    private final Color BUTTON_HOVER = new Color(135, 206, 250);
    private final Color ELEMENT_COLOR = new Color(100, 149, 237);
    private final Color MID_COLOR = new Color(255, 165, 0);
    private final Color FOUND_COLOR = new Color(50, 205, 50);
    private final Color ELIMINATED_COLOR = new Color(220, 220, 220);
    private final Color TEXT_COLOR = Color.WHITE;
    private final Color INPUT_BG = new Color(240, 240, 240);

    // Search state
    private int[] array = {};
    private int target = 22;
    private int low = 0;
    private int high = 0;
    private int mid = -1;
    private boolean isSearching = false;
    private boolean isFound = false;
    private Timer autoRunTimer;

    private TextField arrayInput = new ModernTextField("2,5,8,12,16,22,25,30,35,40", 25);
    private TextField targetInput = new ModernTextField("22", 5);
    private Label statusLabel = new ModernLabel("Click 'Initialize' to begin");
    private Label midLabel = new ModernLabel("Mid: -");  // New label for mid value
    private Button initBtn = new ModernButton("Initialize");
    private Button startBtn = new ModernButton("Start");
    private Button nextBtn = new ModernButton("Next");
    private Button resetBtn = new ModernButton("Reset");
    private Button autoBtn = new ModernButton("Auto");

    //Custom panel where the array and search progress are drawn.
    private Panel arrayPanel = new Panel() 
    {
        @Override
        public void paint(Graphics g) 
        {
            super.paint(g);
            drawArray(g);
        }
    };

    public BinarySearch() 
    {
        super("Binary Search Visualizer");
        setupWindow();
        setupHeader();
        setupArrayPanel();
        setupEventHandlers();
        autoRunTimer = new Timer(1200, e -> binarySearchStep());
        setVisible(true);
    }

    private void setupWindow() 
    {
        setSize(900, 500);
        setBackground(Color.WHITE);
        setLayout(new BorderLayout());
        setFont(new Font("Segoe UI", Font.PLAIN, 12));
    }
    //Creates a top panel for input fields and buttons.
    private void setupHeader() 
    {
        Panel header = new Panel(new GridBagLayout());
        header.setBackground(HEADER_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 1: Inputs
        gbc.gridy = 0;
        gbc.gridx = 0;
        header.add(new ModernLabel("Array:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1;
        header.add(arrayInput, gbc);
        
        gbc.gridx = 2;
        gbc.weightx = 0;
        header.add(new ModernLabel("Target:"), gbc);
        
        gbc.gridx = 3;
        header.add(targetInput, gbc);
        
        gbc.gridx = 4;
        header.add(initBtn, gbc);

        // Row 2: Controls and status
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        header.add(statusLabel, gbc);
        
        gbc.gridwidth = 1;
        gbc.gridx = 2;
        header.add(midLabel, gbc);  // Add mid label to header
        
        gbc.gridx = 3;
        header.add(startBtn, gbc);
        
        gbc.gridx = 4;
        header.add(nextBtn, gbc);
        
        gbc.gridx = 5;
        header.add(resetBtn, gbc);
        
        gbc.gridx = 6;
        header.add(autoBtn, gbc);

        startBtn.setEnabled(false);
        nextBtn.setEnabled(false);
        resetBtn.setEnabled(false);
        autoBtn.setEnabled(false);

        add(header, BorderLayout.NORTH);
    }

    private void setupArrayPanel() 
    {
        arrayPanel.setBackground(Color.WHITE);
        add(arrayPanel, BorderLayout.CENTER);
    }

    private void drawArray(Graphics g) 
    {
        if (array.length == 0) return;
        //calculates the possitions of array elements.
        int width = arrayPanel.getWidth();
        int height = arrayPanel.getHeight();
        int elementWidth = Math.min(60, width / array.length - 5);
        int startX = (width - (elementWidth + 5) * array.length) / 2;
        
        // Draw legend
        g.setColor(Color.BLACK);
        g.drawString("Legend:", 20, 20);
        drawLegendItem(g, 80, 15, ELEMENT_COLOR, "Active");//blue
        drawLegendItem(g, 160, 15, MID_COLOR, "Mid");//orange
        drawLegendItem(g, 230, 15, FOUND_COLOR, "Found");//green
        drawLegendItem(g, 300, 15, ELIMINATED_COLOR, "Eliminated");//grey
        
        // Draw array elements
        for (int i = 0; i < array.length; i++) 
        {
            int x = startX + i * (elementWidth + 5);
            int y = height / 2 - 30;
            
            Color color = ELEMENT_COLOR;
            if (isSearching) 
            {
                if (isFound && array[i] == target) 
                {
                    color = FOUND_COLOR;
                } else if (i == mid) 
                {
                    color = MID_COLOR;
                } else if (i < low || i > high) 
                {
                    color = ELIMINATED_COLOR;
                }
            }
            
            g.setColor(color);
            g.fillRoundRect(x, y, elementWidth, 60, 10, 10);
            g.setColor(Color.WHITE);
            g.drawRoundRect(x, y, elementWidth, 60, 10, 10);
            
            // Draw value and index
            g.setColor(Color.BLACK);
            FontMetrics fm = g.getFontMetrics();
            String val = Integer.toString(array[i]);
            g.drawString(val, x + (elementWidth - fm.stringWidth(val)) / 2, y + 35);
            g.drawString(Integer.toString(i), x + (elementWidth - fm.stringWidth(Integer.toString(i))) / 2, y + 15);
            
            // Highlight mid point
            if (i == mid && isSearching) 
            {
                g.setColor(MID_COLOR);
                g.drawString("MID", x + (elementWidth - fm.stringWidth("MID")) / 2, y + 55);
            }
        }
    }

    private void drawLegendItem(Graphics g, int x, int y, Color color, String text) 
    {
        g.setColor(color);
        g.fillRect(x, y, 15, 15);
        g.setColor(Color.BLACK);
        g.drawString(text, x + 20, y + 12);
    }

    private void initializeArray() 
    {
        try {
            String[] parts = arrayInput.getText().split(",");
            array = new int[parts.length];
            for (int i = 0; i < parts.length; i++) {
                array[i] = Integer.parseInt(parts[i].trim());
            }
            
            for (int i = 1; i < array.length; i++) {
                if (array[i] < array[i-1]) {
                    showError("Array must be sorted in ascending order");
                    return;
                }
            }
            
            target = Integer.parseInt(targetInput.getText().trim());
            resetSearchState();
            statusLabel.setText("Initialized. Target: " + target);
            midLabel.setText("Mid: -");
            arrayPanel.repaint();
        } catch (NumberFormatException ex) {
            showError("Please enter valid numbers");
        }
    }

    private void resetSearchState() {
        low = 0;
        high = array.length - 1;
        mid = -1;
        isSearching = false;
        isFound = false;
        startBtn.setEnabled(true);
        resetBtn.setEnabled(true);
        autoBtn.setEnabled(true);
        nextBtn.setEnabled(false);
        
        if (autoRunTimer.isRunning()) {
            autoRunTimer.stop();
            autoBtn.setLabel("Auto");
        }
    }

    private void binarySearchStep() {
        if (low > high) {
            statusLabel.setText(target + " not found");
            midLabel.setText("Mid: -");
            endSearch();
            return;
        }
        
        mid = low + (high - low) / 2;
        midLabel.setText("Mid: " + mid + " (value=" + array[mid] + ")");  // Update mid label
        
        if (array[mid] == target) {
            statusLabel.setText("Found " + target + " at index " + mid);
            isFound = true;
            endSearch();
        } else if (array[mid] < target) {
            statusLabel.setText(array[mid] + " < " + target + " → Searching right");
            low = mid + 1;
        } else {
            statusLabel.setText(array[mid] + " > " + target + " → Searching left");
            high = mid - 1;
        }
        
        arrayPanel.repaint();
    }

    private void endSearch() {
        isSearching = false;
        nextBtn.setEnabled(false);
        autoBtn.setEnabled(false);
        if (autoRunTimer.isRunning()) 
        {
            autoRunTimer.stop();
            autoBtn.setLabel("Auto");
        }
        arrayPanel.repaint();
    }

    private void startSearch() 
    {
        isSearching = true;
        isFound = false;
        low = 0;
        high = array.length - 1;
        startBtn.setEnabled(false);
        nextBtn.setEnabled(true);
        autoBtn.setEnabled(true);
        statusLabel.setText("Searching for " + target);
        midLabel.setText("Mid: -");
        arrayPanel.repaint();
    }

    private void reset() 
    {
        resetSearchState();
        statusLabel.setText("Reset. Ready to search for " + target);
        midLabel.setText("Mid: -");
        arrayPanel.repaint();
    }

    private void toggleAutoRun() 
    {
        if (autoRunTimer.isRunning()) 
        {
            autoRunTimer.stop();
            autoBtn.setLabel("Auto");
            nextBtn.setEnabled(true);
        } else 
        {
            autoRunTimer.start();
            autoBtn.setLabel("Pause");
            nextBtn.setEnabled(false);
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void setupEventHandlers() {
        initBtn.addActionListener(e -> initializeArray());
        startBtn.addActionListener(e -> startSearch());
        nextBtn.addActionListener(e -> binarySearchStep());
        resetBtn.addActionListener(e -> reset());
        autoBtn.addActionListener(e -> toggleAutoRun());
        
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                if (autoRunTimer != null && autoRunTimer.isRunning()) {
                    autoRunTimer.stop();
                }
                dispose();
            }
        });
    }

    // Custom UI component classes
    class ModernTextField extends TextField {
        public ModernTextField(String text, int cols) {
            super(text, cols);
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            setBackground(INPUT_BG);
        }
    }

    class ModernLabel extends Label {
        public ModernLabel(String text) {
            super(text);
            setForeground(TEXT_COLOR);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
        }
    }

    class ModernButton extends Button {
        public ModernButton(String label) {
            super(label);
            setBackground(BUTTON_COLOR);
            setForeground(TEXT_COLOR);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setFocusable(false);
            
            addMouseListener(new MouseAdapter() 
            {
                public void mouseEntered(MouseEvent e) 
                {
                    setBackground(BUTTON_HOVER);
                }
                public void mouseExited(MouseEvent e) 
                {
                    setBackground(BUTTON_COLOR);
                }
            });
        }
    }

    public static void main(String[] args) {
        new BinarySearch();
    }
}