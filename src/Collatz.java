import org.knowm.xchart.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;


public class Collatz extends JFrame {
    private XYChart chart;
    private JPanel chartPanel;
    private JTextField inputField;
    private Timer animationTimer;


    public static void main(String[] args) {
        // creates a thread for the program.
        SwingUtilities.invokeLater(() -> new Collatz());
    }

    public Collatz() {
        // creates the window, uses flow layout for heading
        setTitle("Collatz Conjecture");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new FlowLayout());

        JLabel label = new JLabel("Enter Start Number: ");
        inputField = new JTextField(10);

        JButton generateButton = new JButton("Generate Graph");
        JButton clearButton = new JButton("Clear Graph");

        inputPanel.add(label);
        inputPanel.add(inputField);
        inputPanel.add(generateButton);
        inputPanel.add(clearButton);

        add(inputPanel, BorderLayout.NORTH);

        chart = new XYChartBuilder()
                .width(800)
                .height(400)
                .title("Collatz Conjecture")
                .xAxisTitle("Step")
                .yAxisTitle("Current Number")
                .build();

        // adds the graph underneath of the flow layout head
        chartPanel = new JPanel();
        chartPanel.setLayout(new BorderLayout());
        XChartPanel<XYChart> chartWrapper = new XChartPanel<>(chart);
        chartPanel.add(chartWrapper, BorderLayout.CENTER);

        add(chartPanel, BorderLayout.CENTER);

        // IntelliJ liked this better as a Lambda
        // Also had to check if the input is valid twice.
        generateButton.addActionListener(e -> {
            try {
                int startNumber = Integer.parseInt(inputField.getText());

                if (startNumber <= 0) {
                    showErrorDialog();
                    return;
                }

                List<Integer> sequence = generateCollatzSequence(startNumber);
                animateSequence(sequence);
            } catch (NumberFormatException ex) {
                showErrorDialog();
            }
        });
        // lambda for chart reset
        clearButton.addActionListener(e -> resetChart());
        setVisible(true);
    }
    // errors get sent here.
    private void showErrorDialog() {
        ImageIcon icon = new ImageIcon("src\\dc3tbbd3.png");
        JLabel label = new JLabel("That's an invalid number, I'm sure you're a chill guy: ", icon, JLabel.CENTER);
        label.setHorizontalTextPosition(JLabel.CENTER);
        label.setVerticalTextPosition(JLabel.TOP);
        JOptionPane.showMessageDialog(null, label, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private List<Integer> generateCollatzSequence(int startNumber) {
        List<Integer> sequence = new ArrayList<>();
        int n = startNumber;
        while (n != 1) {
            sequence.add(n);
            n = (n % 2 == 0) ? n / 2 : 3 * n + 1;
        }
        sequence.add(1);
        return sequence;
    }
    private void animateSequence(List<Integer> sequence) {

        List<Integer> xData = new ArrayList<>();
        List<Integer> yData = new ArrayList<>();
        int[] currentIndex = {0};
        // makes the animation speed based on the "length" of sequence.
        int animationSpeed = Math.max(100, 1000 / sequence.size());

        if (animationTimer != null && animationTimer.isRunning()) {
            animationTimer.stop();
        }

        animationTimer = new Timer(animationSpeed, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (currentIndex[0] < sequence.size()) {
                    xData.add(currentIndex[0]);
                    yData.add(sequence.get(currentIndex[0]));

                    if (currentIndex[0] == 0) {
                        chart.addSeries("Collatz Sequence", xData, yData);
                    } else {
                        chart.updateXYSeries("Collatz Sequence", xData, yData, null);
                    }


                    chartPanel.repaint();
                    currentIndex[0]++;
                } else {
                    animationTimer.stop();
                }
            }
        });

        resetChart();
        animationTimer.start();
    }
    private void resetChart() {
        // The tutorial I watched wrote it like this.
        // resets the chart and the timer
        chart = new XYChartBuilder()
                .width(800)
                .height(400)
                .title("Collatz Sequence")
                .xAxisTitle("Step")
                .yAxisTitle("Number")
                .build();

        inputField.setText("");
        if (animationTimer != null) {
            animationTimer.stop();
        }
        chartPanel.removeAll();
        XChartPanel<XYChart> chartWrapper = new XChartPanel<>(chart);
        chartPanel.add(chartWrapper, BorderLayout.CENTER);
        chartPanel.revalidate();
        chartPanel.repaint();
        
    }
}