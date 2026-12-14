package simulation;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class SimulationDashboard extends JFrame {

    private final Color background = new Color(15, 23, 42);
    private final Color sidebarBg = new Color(17, 24, 39);
    private final Color panelColor = new Color(30, 41, 59);
    private final Color borderColor = new Color(51, 65, 85);
    private final Color blue = new Color(59, 130, 246);
    private final Color blueDark = new Color(37, 99, 235);
    private final Color white = Color.WHITE;
    private final Color light = new Color(203, 213, 225);
    private final Color muted = new Color(148, 163, 184);
    private final Color green = new Color(74, 222, 128);
    private final Color yellow = new Color(250, 204, 21);
    private final Color red = new Color(248, 113, 113);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardContainer = new JPanel(cardLayout);
    private final List<JButton> navButtons = new ArrayList<>();

    private ParticlePanel particlePanel;

    private JComboBox<String> modeSelector;
    private JComboBox<String> animationSelector;
    private JSpinner threadSelector;

    private JLabel statusLabel;
    private JLabel timeLabel;
    private JLabel deviationLabel;
    private JLabel encountersLabel;

    private JButton startButton;
    private JButton resetButton;

    private JButton compareButton;
    private JLabel comparisonStatus;
    private JLabel comparisonSummary;
    private DefaultTableModel comparisonModel;
    private BarChartPanel chartPanel;

    private Simulation referenceCache;

    private SimulationDashboard() {

        setTitle("Particle Lab | Parallel Computing");

        setSize(1250, 850);

        setMinimumSize(new Dimension(1000, 680));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        getContentPane().setBackground(background);

        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);

        add(createMainContent(), BorderLayout.CENTER);

        cardLayout.show(cardContainer, "simulation");

        if (!navButtons.isEmpty()) {
            setActiveNav(navButtons.get(0));
        }
    }

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();

        sidebar.setPreferredSize(new Dimension(232, 0));

        sidebar.setBackground(sidebarBg);

        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        sidebar.setBorder(new EmptyBorder(26, 16, 24, 16));

        JPanel brand = new JPanel();

        brand.setOpaque(false);

        brand.setLayout(new BoxLayout(brand, BoxLayout.X_AXIS));

        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        brand.add(new LogoIcon(24));

        brand.add(Box.createHorizontalStrut(10));

        JLabel name = new JLabel("PARTICLE LAB");

        name.setForeground(white);

        name.setFont(new Font("Segoe UI", Font.BOLD, 17));

        brand.add(name);

        brand.add(Box.createHorizontalGlue());

        sidebar.add(brand);

        JLabel tagline = new JLabel("Parallel Computing Lab");

        tagline.setForeground(muted);

        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(Box.createVerticalStrut(6));

        sidebar.add(tagline);

        sidebar.add(Box.createVerticalStrut(34));

        sidebar.add(createNavButton("Simulation", "simulation"));

        sidebar.add(Box.createVerticalStrut(6));

        sidebar.add(createNavButton("Documentation", "documentation"));

        sidebar.add(Box.createVerticalStrut(6));

        sidebar.add(createNavButton("Comparison", "comparison"));

        sidebar.add(Box.createVerticalStrut(6));

        sidebar.add(createNavButton("Synchronization Lab", "sync"));

        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel(
                "<html><font color='#94a3b8'>N = 2000 particules<br>"
                        + "100 pas de temps</font></html>"
        );

        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        footer.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(footer);

        return sidebar;
    }

    private JButton createNavButton(String text, String card) {

        JButton button = new JButton(text);

        button.setHorizontalAlignment(SwingConstants.LEFT);

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setFocusPainted(false);

        button.setOpaque(true);

        button.setContentAreaFilled(true);

        button.setBackground(sidebarBg);

        button.setForeground(light);

        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        button.setBorder(new EmptyBorder(11, 14, 11, 12));

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        button.putClientProperty("active", Boolean.FALSE);

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {

                if (!Boolean.TRUE.equals(
                        button.getClientProperty("active"))) {

                    button.setBackground(new Color(24, 34, 52));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {

                if (!Boolean.TRUE.equals(
                        button.getClientProperty("active"))) {

                    button.setBackground(sidebarBg);
                }
            }
        });

        button.addActionListener(e -> showCard(card, button));

        navButtons.add(button);

        return button;
    }

    private void showCard(String card, JButton button) {

        cardLayout.show(cardContainer, card);

        setActiveNav(button);
    }

    private void setActiveNav(JButton active) {

        for (JButton button : navButtons) {

            boolean isActive = button == active;

            button.putClientProperty("active", isActive);

            if (isActive) {

                button.setBackground(panelColor);

                button.setForeground(white);

                button.setFont(new Font("Segoe UI", Font.BOLD, 14));

                button.setBorder(BorderFactory.createCompoundBorder(
                        new MatteBorder(0, 4, 0, 0, blue),
                        new EmptyBorder(11, 10, 11, 12)
                ));

            } else {

                button.setBackground(sidebarBg);

                button.setForeground(light);

                button.setFont(new Font("Segoe UI", Font.PLAIN, 14));

                button.setBorder(new EmptyBorder(11, 14, 11, 12));
            }

            button.repaint();
        }
    }

    private JPanel createMainContent() {

        cardContainer.setBackground(background);

        cardContainer.add(createSimulationPage(), "simulation");

        cardContainer.add(createDocumentationPage(), "documentation");

        cardContainer.add(createComparisonPage(), "comparison");

        cardContainer.add(createSyncLabPage(), "sync");

        return cardContainer;
    }

    private JPanel createSimulationPage() {

        JPanel page = new JPanel(new BorderLayout(0, 18));

        page.setBackground(background);

        page.setBorder(new EmptyBorder(24, 24, 24, 24));

        statusLabel = new JLabel("● READY");

        statusLabel.setForeground(green);

        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        page.add(createHeader(
                "Particle Simulation",
                "Mouvement des particules en temps réel et modes d'exécution",
                statusLabel
        ), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 15));

        center.setOpaque(false);

        center.add(createControls(), BorderLayout.NORTH);

        particlePanel = new ParticlePanel();

        center.add(particlePanel, BorderLayout.CENTER);

        page.add(center, BorderLayout.CENTER);

        page.add(createStatistics(), BorderLayout.SOUTH);

        return page;
    }

    private JPanel createHeader(String title,
                                String subtitle,
                                JLabel right) {

        JPanel header = new JPanel(new BorderLayout());

        header.setOpaque(false);

        JPanel texts = new JPanel();

        texts.setOpaque(false);

        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel(title);

        heading.setForeground(white);

        heading.setFont(new Font("Segoe UI", Font.BOLD, 26));

        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel(subtitle);

        sub.setForeground(muted);

        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        texts.add(heading);

        texts.add(Box.createVerticalStrut(6));

        texts.add(sub);

        header.add(texts, BorderLayout.WEST);

        if (right != null) {
            header.add(right, BorderLayout.EAST);
        }

        return header;
    }

    private JPanel createControls() {

        JPanel controls = new JPanel(new FlowLayout(
                FlowLayout.LEFT,
                14,
                12
        ));

        controls.setBackground(panelColor);

        controls.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                new EmptyBorder(4, 10, 4, 10)
        ));

        modeSelector = new JComboBox<>(new String[] {
                "Sequential",
                "Parallel Simple",
                "Monitor Barrier",
                "ReentrantLock Barrier",
                "Semaphore Barrier"
        });

        animationSelector = new JComboBox<>(new String[] {
                "Instant",
                "Fast",
                "Normal",
                "Slow"
        });

        animationSelector.setSelectedItem("Normal");

        threadSelector = new JSpinner(
                new SpinnerNumberModel(4, 1, 8, 1)
        );

        styleCombo(modeSelector);

        styleCombo(animationSelector);

        styleSpinner(threadSelector);

        startButton = createPrimaryButton("▶  Start Simulation");

        startButton.addActionListener(e -> lancerSimulation());

        resetButton = createSecondaryButton("Reset");

        resetButton.addActionListener(e -> resetSimulation());

        controls.add(createLabel("Execution mode"));

        controls.add(modeSelector);

        controls.add(createLabel("Threads"));

        controls.add(threadSelector);

        controls.add(createLabel("Animation"));

        controls.add(animationSelector);

        controls.add(startButton);

        controls.add(resetButton);

        return controls;
    }

    private void styleCombo(JComboBox<String> combo) {

        combo.setBackground(new Color(51, 65, 85));

        combo.setForeground(white);

        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        combo.setFocusable(false);
    }

    private void styleSpinner(JSpinner spinner) {

        spinner.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JSpinner.DefaultEditor editor =
                (JSpinner.DefaultEditor) spinner.getEditor();

        editor.getTextField().setBackground(new Color(51, 65, 85));

        editor.getTextField().setForeground(white);

        editor.getTextField().setCaretColor(white);

        editor.getTextField().setHorizontalAlignment(SwingConstants.CENTER);

        editor.getTextField().setBorder(new EmptyBorder(4, 6, 4, 6));
    }

    private JButton createPrimaryButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(blue);

        button.setForeground(white);

        button.setFont(new Font("Segoe UI", Font.BOLD, 13));

        button.setFocusPainted(false);

        button.setOpaque(true);

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.setBorder(new EmptyBorder(10, 18, 10, 18));

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {

                if (button.isEnabled()) {
                    button.setBackground(blueDark);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {

                button.setBackground(blue);
            }
        });

        return button;
    }

    private JButton createSecondaryButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(panelColor);

        button.setForeground(light);

        button.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        button.setFocusPainted(false);

        button.setOpaque(true);

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                new EmptyBorder(9, 16, 9, 16)
        ));

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {

                if (button.isEnabled()) {
                    button.setBackground(new Color(51, 65, 85));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {

                button.setBackground(panelColor);
            }
        });

        return button;
    }

    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);

        label.setForeground(light);

        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        return label;
    }

    private JPanel createStatistics() {

        JPanel statistics = new JPanel(new GridLayout(1, 3, 15, 0));

        statistics.setOpaque(false);

        timeLabel = createValueLabel("-- ms");

        deviationLabel = createValueLabel("--");

        encountersLabel = createValueLabel("--");

        statistics.add(createStatCard(
                "Execution Time",
                timeLabel,
                blue
        ));

        statistics.add(createStatCard(
                "Maximum Deviation",
                deviationLabel,
                green
        ));

        statistics.add(createStatCard(
                "Close Encounters",
                encountersLabel,
                yellow
        ));

        return statistics;
    }

    private JLabel createValueLabel(String value) {

        JLabel label = new JLabel(value);

        label.setForeground(white);

        label.setFont(new Font("Segoe UI", Font.BOLD, 22));

        return label;
    }

    private JPanel createStatCard(String title,
                                  JLabel value,
                                  Color accent) {

        JPanel card = new JPanel();

        card.setBackground(panelColor);

        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                new EmptyBorder(15, 16, 15, 16)
        ));

        JPanel top = new JPanel();

        top.setOpaque(false);

        top.setLayout(new BoxLayout(top, BoxLayout.X_AXIS));

        top.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel dot = new JLabel("●");

        dot.setForeground(accent);

        dot.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        JLabel heading = new JLabel("  " + title);

        heading.setForeground(muted);

        heading.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        top.add(dot);

        top.add(heading);

        top.add(Box.createHorizontalGlue());

        card.add(top);

        card.add(Box.createVerticalStrut(12));

        value.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(value);

        return card;
    }

    private void lancerSimulation() {

        final SimulationEngine.Mode mode =
                SimulationEngine.Mode.fromLabel(
                        (String) modeSelector.getSelectedItem()
                );

        final int threads = (int) threadSelector.getValue();

        final long delay = delayForAnimation(
                (String) animationSelector.getSelectedItem()
        );

        setBusy(true);

        timeLabel.setText("-- ms");

        deviationLabel.setText("--");

        encountersLabel.setText("--");

        particlePanel.clear();

        setStatus("● RUNNING", yellow);

        new SwingWorker<Object[], Void>() {

            @Override
            protected Object[] doInBackground() throws Exception {

                Simulation reference = referenceCache;

                if (mode != SimulationEngine.Mode.SEQUENTIAL
                        && reference == null) {

                    SwingUtilities.invokeLater(
                            () -> setStatus("● PREPARING", yellow)
                    );

                    reference = Main.executerSequentiel();

                    referenceCache = reference;
                }

                final Simulation referenceForDeviation = reference;

                SimulationEngine engine = new SimulationEngine(
                        mode,
                        threads,
                        delay,
                        (xs, ys, step, total) -> {

                            int percent = (int) Math.round(
                                    (step + 1) * 100.0 / total
                            );

                            SwingUtilities.invokeLater(() -> {

                                particlePanel.setFrame(
                                        xs,
                                        ys,
                                        step,
                                        total,
                                        mode.label
                                );

                                setStatus(
                                        "● RUNNING  " + percent + "%",
                                        yellow
                                );
                            });
                        }
                );

                SimulationEngine.Result result = engine.run();

                if (mode == SimulationEngine.Mode.SEQUENTIAL) {
                    referenceCache = result.simulation;
                }

                Simulation referenceUsed =
                        mode == SimulationEngine.Mode.SEQUENTIAL
                                ? result.simulation
                                : referenceForDeviation;

                double deviation =
                        result.simulation.ecartMax(referenceUsed);

                return new Object[] { result, deviation };
            }

            @Override
            protected void done() {

                try {

                    Object[] data = get();

                    SimulationEngine.Result result =
                            (SimulationEngine.Result) data[0];

                    double deviation = (Double) data[1];

                    timeLabel.setText(String.format(
                            "%.2f ms",
                            result.computeTimeMs
                    ));

                    deviationLabel.setText(String.format(
                            "%.8f",
                            deviation
                    ));

                    encountersLabel.setText(
                            String.valueOf(result.encounters)
                    );

                    setStatus("● COMPLETED", green);

                } catch (Exception ex) {

                    Throwable cause = ex.getCause() != null
                            ? ex.getCause()
                            : ex;

                    setStatus("● ERROR", red);

                    JOptionPane.showMessageDialog(
                            SimulationDashboard.this,
                            String.valueOf(cause),
                            "Simulation error",
                            JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    setBusy(false);
                }
            }

        }.execute();
    }

    private void resetSimulation() {

        particlePanel.clear();

        timeLabel.setText("-- ms");

        deviationLabel.setText("--");

        encountersLabel.setText("--");

        setStatus("● READY", green);
    }

    private long delayForAnimation(String mode) {

        if ("Instant".equals(mode)) {
            return 0;
        }

        if ("Fast".equals(mode)) {
            return 12;
        }

        if ("Slow".equals(mode)) {
            return 60;
        }

        return 30;
    }

    private void setStatus(String text, Color color) {

        statusLabel.setText(text);

        statusLabel.setForeground(color);
    }

    private void setBusy(boolean busy) {

        startButton.setEnabled(!busy);

        resetButton.setEnabled(!busy);

        modeSelector.setEnabled(!busy);

        threadSelector.setEnabled(!busy);

        animationSelector.setEnabled(!busy);

        if (compareButton != null) {
            compareButton.setEnabled(!busy);
        }
    }

    private JComponent createDocumentationPage() {

        JEditorPane doc = new JEditorPane(
                "text/html",
                documentationHtml()
        );

        doc.setEditable(false);

        doc.setOpaque(true);

        doc.setBackground(background);

        doc.setBorder(new EmptyBorder(24, 24, 24, 24));

        doc.putClientProperty(
                JEditorPane.HONOR_DISPLAY_PROPERTIES,
                Boolean.TRUE
        );

        doc.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JScrollPane scroll = new JScrollPane(doc);

        scroll.setBorder(null);

        scroll.getViewport().setBackground(background);

        scroll.getVerticalScrollBar().setUnitIncrement(16);

        scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        return scroll;
    }

    private String documentationHtml() {

        return """
        <html><body style='font-family:Segoe UI, Arial;'>
        <h1><font color='#ffffff'>Particle Lab — Documentation</font></h1>
        <p><font color='#94a3b8'>Simulation de particules et calcul parallèle en Java.
        Cette page décrit chaque partie du projet.</font></p>
        <hr color='#334155'>

        <h2><font color='#60a5fa'>Physique de la simulation</font></h2>
        <font color='#cbd5e1'>
        <ul>
          <li><b>2000 particules</b> initialisées aléatoirement (graine 42) dans un carré 100 × 100.</li>
          <li>Chaque pas effectue deux phases : le <b>calcul des accélérations</b> puis
              la <b>mise à jour des positions</b>.</li>
          <li>L'interaction utilise une gravité adoucie :
              <b>f = 1 / (d² + ε²)^(3/2)</b>, ce qui évite une force infinie lorsque deux
              particules se rapprochent.</li>
          <li>L'intégration est une méthode d'Euler explicite :
              <b>v += a·DT</b> puis <b>p += v·DT</b> avec <b>DT = 0.01</b>.</li>
          <li>La simulation comporte <b>100 pas de temps</b>. Le seuil de « rencontre »
              est de <b>0.5</b>.</li>
          <li>Le coût du calcul des accélérations est en <b>O(N²)</b> : c'est la partie
              à paralléliser.</li>
        </ul>
        </font>

        <h2><font color='#60a5fa'>1 · Version séquentielle</font></h2>
        <font color='#cbd5e1'>
        Un seul thread exécute la boucle complète. C'est la <b>référence</b> : le résultat
        obtenu sert à mesurer l'écart maximal des versions parallèles. Elle est simple mais
        n'exploite qu'un seul cœur du processeur.
        </font>

        <h2><font color='#60a5fa'>2 · Parallèle simple</font></h2>
        <font color='#cbd5e1'>
        À chaque pas, <b>T threads</b> sont créés. Chaque thread calcule les accélérations
        d'une tranche de particules, puis le thread principal attend la fin de tous les
        threads (<b>join</b>) avant de déplacer les particules. Le parallélisme est réel,
        mais la création de nouveaux threads à chaque pas ajoute un surcoût.
        </font>

        <h2><font color='#60a5fa'>3 · Barrière Monitor</font></h2>
        <font color='#cbd5e1'>
        Les threads sont <b>persistants</b> : ils sont créés une seule fois. Ils se
        synchronisent avec une barrière basée sur <b>synchronized / wait / notifyAll</b>.
        Deux rendez-vous ont lieu par pas : après le calcul, puis après le déplacement.
        La barrière utilise un compteur et un numéro de génération pour être réutilisable.
        </font>

        <h2><font color='#60a5fa'>4 · Barrière ReentrantLock</font></h2>
        <font color='#cbd5e1'>
        Même algorithme que la barrière Monitor, mais la section critique est protégée par
        un <b>ReentrantLock</b> et les threads attendent avec une <b>Condition</b>
        (<b>await / signalAll</b>). Cela permet un contrôle plus fin du verrouillage et de
        l'attente.
        </font>

        <h2><font color='#60a5fa'>5 · Barrière Sémaphore</font></h2>
        <font color='#cbd5e1'>
        La synchronisation utilise des <b>java.util.concurrent.Semaphore</b>. Un sémaphore
        <b>mutex</b> protège le compteur, et un sémaphore <b>gate</b> par génération bloque
        les threads tant que tous ne sont pas arrivés. Le dernier thread arrivé libère la
        génération, ce qui réveille tous les autres. Cette version est sans attente active et
        réutilisable à chaque pas.
        </font>

        <h2><font color='#60a5fa'>Statistiques affichées</font></h2>
        <font color='#cbd5e1'>
        <ul>
          <li><b>Execution Time</b> : temps de calcul pur (hors animation).</li>
          <li><b>Maximum Deviation</b> : écart maximal de position par rapport au séquentiel.
              Il doit rester proche de 0, ce qui prouve que le parallèle est correct.</li>
          <li><b>Close Encounters</b> : nombre de particules ayant un voisin très proche
              (distance &lt; 0.5).</li>
        </ul>
        </font>

        <p><font color='#94a3b8'>Astuce : choisissez « Instant » dans le sélecteur
        Animation pour exécuter sans ralentissement visuel, ou « Slow » pour bien observer
        le mouvement.</font></p>
        </body></html>
        """;
    }

    private JComponent createComparisonPage() {

        JPanel page = new JPanel(new BorderLayout(0, 18));

        page.setBackground(background);

        page.setBorder(new EmptyBorder(24, 24, 24, 24));

        comparisonStatus = new JLabel("● READY");

        comparisonStatus.setForeground(green);

        comparisonStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));

        page.add(createHeader(
                "Mode Comparison",
                "Comparaison des stratégies séquentielle et parallèles",
                comparisonStatus
        ), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 15));

        body.setOpaque(false);

        JPanel toolbar = new JPanel(new FlowLayout(
                FlowLayout.LEFT,
                12,
                0
        ));

        toolbar.setOpaque(false);

        compareButton = createPrimaryButton("▶  Lancer la comparaison");

        compareButton.addActionListener(e -> lancerComparaison());

        comparisonSummary = new JLabel(" ");

        comparisonSummary.setForeground(muted);

        comparisonSummary.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        toolbar.add(compareButton);

        toolbar.add(comparisonSummary);

        body.add(toolbar, BorderLayout.NORTH);

        comparisonModel = new DefaultTableModel(
                new Object[] {
                        "Mode",
                        "Threads",
                        "Temps (ms)",
                        "Accélération",
                        "Écart max",
                        "Rencontres"
                },
                0
        ) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(comparisonModel);

        styleTable(table);

        JScrollPane scroll = new JScrollPane(table);

        scroll.setBorder(BorderFactory.createLineBorder(borderColor));

        scroll.getViewport().setBackground(panelColor);

        scroll.getVerticalScrollBar().setUnitIncrement(16);

        chartPanel = new BarChartPanel();

        JPanel center = new JPanel(new BorderLayout(0, 15));

        center.setOpaque(false);

        center.add(scroll, BorderLayout.CENTER);

        center.add(chartPanel, BorderLayout.SOUTH);

        body.add(center, BorderLayout.CENTER);

        page.add(body, BorderLayout.CENTER);

        return page;
    }

    private void styleTable(JTable table) {

        table.setBackground(panelColor);

        table.setForeground(white);

        table.setGridColor(borderColor);

        table.setRowHeight(32);

        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        table.setSelectionBackground(blueDark);

        table.setSelectionForeground(white);

        table.setFillsViewportHeight(true);

        table.setShowVerticalLines(false);

        DefaultTableCellRenderer cell = new DefaultTableCellRenderer();

        cell.setBorder(new EmptyBorder(0, 12, 0, 12));

        table.setDefaultRenderer(Object.class, cell);

        DefaultTableCellRenderer header = new DefaultTableCellRenderer();

        header.setBackground(new Color(51, 65, 85));

        header.setForeground(white);

        header.setFont(new Font("Segoe UI", Font.BOLD, 12));

        header.setBorder(new EmptyBorder(8, 12, 8, 12));

        table.getTableHeader().setDefaultRenderer(header);

        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
    }

    private void lancerComparaison() {

        final int threads = (int) threadSelector.getValue();

        setComparisonBusy(true);

        comparisonModel.setRowCount(0);

        comparisonSummary.setText(" ");

        chartPanel.clear();

        comparisonStatus.setText("● RUNNING…");

        comparisonStatus.setForeground(yellow);

        new SwingWorker<Object[][], Void>() {

            @Override
            protected Object[][] doInBackground() throws Exception {

                Object[][] rows = new Object[5][];

                long t0 = System.nanoTime();

                Simulation reference = Main.executerSequentiel();

                double sequentialTime =
                        (System.nanoTime() - t0) / 1e6;

                rows[0] = new Object[] {
                        "Sequential",
                        threads,
                        sequentialTime,
                        1.0,
                        0.0,
                        Main.compterRencontres(reference)
                };

                long t1 = System.nanoTime();

                Simulation simple = Main.executerSimple(threads);

                double simpleTime =
                        (System.nanoTime() - t1) / 1e6;

                rows[1] = new Object[] {
                        "Parallel Simple",
                        threads,
                        simpleTime,
                        sequentialTime / simpleTime,
                        simple.ecartMax(reference),
                        Main.compterRencontres(simple)
                };

                Main.Resultat monitor = Main.executerPersistant(
                        threads,
                        "Monitor Barrier",
                        false
                );

                rows[2] = new Object[] {
                        "Monitor Barrier",
                        threads,
                        monitor.temps,
                        sequentialTime / monitor.temps,
                        monitor.simulation.ecartMax(reference),
                        Main.compterRencontres(monitor.simulation)
                };

                Main.Resultat lock = Main.executerPersistant(
                        threads,
                        "ReentrantLock Barrier",
                        false
                );

                rows[3] = new Object[] {
                        "ReentrantLock Barrier",
                        threads,
                        lock.temps,
                        sequentialTime / lock.temps,
                        lock.simulation.ecartMax(reference),
                        Main.compterRencontres(lock.simulation)
                };

                Main.Resultat semaphore = Main.executerPersistant(
                        threads,
                        "Semaphore Barrier",
                        false
                );

                rows[4] = new Object[] {
                        "Semaphore Barrier",
                        threads,
                        semaphore.temps,
                        sequentialTime / semaphore.temps,
                        semaphore.simulation.ecartMax(reference),
                        Main.compterRencontres(semaphore.simulation)
                };

                return rows;
            }

            @Override
            protected void done() {

                try {

                    Object[][] rows = get();

                    String[] labels = new String[rows.length];

                    double[] times = new double[rows.length];

                    int fastest = 0;

                    for (int i = 0; i < rows.length; i++) {

                        String name = (String) rows[i][0];

                        double time = ((Number) rows[i][2])
                                .doubleValue();

                        double speedup = ((Number) rows[i][3])
                                .doubleValue();

                        double deviation = ((Number) rows[i][4])
                                .doubleValue();

                        Object encounters = rows[i][5];

                        comparisonModel.addRow(new Object[] {
                                name,
                                rows[i][1],
                                String.format("%.2f", time),
                                String.format("%.2f×", speedup),
                                String.format("%.6f", deviation),
                                encounters
                        });

                        labels[i] = name;

                        times[i] = time;

                        if (i > 0 && time < times[fastest]) {
                            fastest = i;
                        }
                    }

                    chartPanel.setData(labels, times);

                    double bestTime = times[fastest];

                    double bestSpeedup =
                            ((Number) rows[fastest][3]).doubleValue();

                    comparisonSummary.setText(String.format(
                            "Plus rapide : %s — %.2f ms (×%.2f)",
                            labels[fastest],
                            bestTime,
                            bestSpeedup
                    ));

                    comparisonStatus.setText("● COMPLETED");

                    comparisonStatus.setForeground(green);

                } catch (Exception ex) {

                    Throwable cause = ex.getCause() != null
                            ? ex.getCause()
                            : ex;

                    comparisonStatus.setText("● ERROR");

                    comparisonStatus.setForeground(red);

                    JOptionPane.showMessageDialog(
                            SimulationDashboard.this,
                            String.valueOf(cause),
                            "Comparison error",
                            JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    setComparisonBusy(false);
                }
            }

        }.execute();
    }

    private void setComparisonBusy(boolean busy) {

        compareButton.setEnabled(!busy);

        startButton.setEnabled(!busy);

        threadSelector.setEnabled(!busy);

        resetButton.setEnabled(!busy);
    }

    private JComponent createSyncLabPage() {

        JEditorPane doc = new JEditorPane(
                "text/html",
                syncLabHtml()
        );

        doc.setEditable(false);

        doc.setOpaque(true);

        doc.setBackground(background);

        doc.setBorder(new EmptyBorder(24, 24, 24, 24));

        doc.putClientProperty(
                JEditorPane.HONOR_DISPLAY_PROPERTIES,
                Boolean.TRUE
        );

        doc.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JScrollPane scroll = new JScrollPane(doc);

        scroll.setBorder(null);

        scroll.getViewport().setBackground(background);

        scroll.getVerticalScrollBar().setUnitIncrement(16);

        scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        return scroll;
    }

    private String syncLabHtml() {

        return """
        <html><body style='font-family:Segoe UI, Arial;'>
        <h1><font color='#ffffff'>Synchronization Lab</font></h1>
        <p><font color='#94a3b8'>Comprendre les mécanismes de synchronisation utilisés
        pour paralléliser la simulation.</font></p>
        <hr color='#334155'>

        <h2><font color='#60a5fa'>Qu'est-ce qu'une barrière ?</font></h2>
        <font color='#cbd5e1'>
        Une <b>barrière</b> est un point de rendez-vous. Chaque thread l'appelle avec
        <b>await()</b> et reste bloqué jusqu'à ce que <b>tous</b> les threads soient arrivés.
        Ensuite, ils repartent ensemble. Ici elle sert à séparer deux phases :
        le calcul des accélérations doit être terminé pour tous avant que les positions
        soient modifiées.
        </font>

        <h2><font color='#60a5fa'>Trois implémentations, un même contrat</font></h2>
        <font color='#cbd5e1'>
        <ul>
          <li><b>MonitorBarrier</b> : utilise un objet verrouillé implicitement
              (<b>synchronized</b>) avec <b>wait()</b> et <b>notifyAll()</b>. Simple et
              lisible, mais un seul verrou pour tout l'objet.</li>
          <li><b>LockBarrier</b> : utilise <b>ReentrantLock</b> et une <b>Condition</b>.
              Offre plus de contrôle (verrous équitables, plusieurs conditions).</li>
          <li><b>SemaphoreBarrier</b> : utilise des <b>Semaphore</b>. Un <b>mutex</b>
              protège le compteur et un <b>gate</b> bloque les arrivants. C'est la version
              demandée en complément du projet.</li>
        </ul>
        </font>

        <h2><font color='#60a5fa'>Principe de la barrière à sémaphores</font></h2>
        <font color='#cbd5e1'>
        <ul>
          <li>Chaque thread acquiert le <b>mutex</b> et incrémente le compteur.</li>
          <li>S'il n'est pas le dernier, il récupère le <b>gate</b> de la génération courante
              et se bloque dessus.</li>
          <li>Le dernier thread remet le compteur à zéro, incrémente la génération,
              puis libère le <b>gate</b> : tous les threads en attente se réveillent.</li>
          <li>Comme chaque génération possède son propre sémaphore, la barrière est
              réutilisable sans conflit entre les pas.</li>
        </ul>
        </font>

        <h2><font color='#60a5fa'>Pourquoi synchroniser après le déplacement ?</font></h2>
        <font color='#cbd5e1'>
        Sans le second rendez-vous, un thread rapide pourrait commencer le calcul du pas
        suivant en lisant des positions que d'autres threads n'ont pas encore mises à jour.
        La barrière garantit que tous les calculs et tous les déplacements d'un pas sont
        terminés avant de passer au suivant.
        </font>

        <h2><font color='#60a5fa'>Et la section critique des rencontres ?</font></h2>
        <font color='#cbd5e1'>
        Le comptage des rencontres est partagé entre les threads. La classe <b>Compteur</b>
        protège le total avec un <b>ReentrantLock</b>, ce qui évite les pertes de mises à
        jour concurrentes. Chaque thread compte localement puis ajoute son résultat.
        </font>

        <p><font color='#94a3b8'>Le sélecteur de mode de la page Simulation propose les trois
        barrières : Monitor, ReentrantLock et Semaphore.</font></p>
        </body></html>
        """;
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            SimulationDashboard dashboard = new SimulationDashboard();

            dashboard.setVisible(true);
        });
    }

    private static class LogoIcon extends JComponent {

        private final int size;

        LogoIcon(int size) {

            this.size = size;

            Dimension dimension = new Dimension(size, size);

            setPreferredSize(dimension);

            setMinimumSize(dimension);

            setMaximumSize(dimension);
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int s = Math.min(getWidth(), getHeight());

            int center = s / 2;

            g2.setColor(new Color(56, 189, 248, 80));

            g2.fillOval(center - 7, center - 7, 14, 14);

            g2.setColor(new Color(59, 130, 246));

            g2.setStroke(new BasicStroke(2.4f));

            g2.drawOval(2, 2, s - 5, s - 5);

            g2.setColor(new Color(125, 211, 252));

            g2.fillOval(center - 3, center - 3, 6, 6);

            g2.dispose();
        }
    }

    private static class BarChartPanel extends JPanel {

        private String[] labels = new String[0];

        private double[] values = new double[0];

        BarChartPanel() {

            setOpaque(false);

            setPreferredSize(new Dimension(10, 176));
        }

        void setData(String[] labels, double[] values) {

            this.labels = labels;

            this.values = values;

            repaint();
        }

        void clear() {

            labels = new String[0];

            values = new double[0];

            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON
            );

            if (values.length == 0) {

                g2.setColor(new Color(148, 163, 184));

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));

                g2.drawString(
                        "Lancez une comparaison pour afficher les temps",
                        12,
                        getHeight() / 2
                );

                g2.dispose();

                return;
            }

            double max = 0;

            for (double value : values) {
                max = Math.max(max, value);
            }

            if (max <= 0) {
                max = 1;
            }

            int labelWidth = 140;

            int rightPad = 90;

            int barHeight = 20;

            int gap = 10;

            int available = Math.max(
                    10,
                    getWidth() - labelWidth - rightPad
            );

            Color[] palette = {
                    new Color(148, 163, 184),
                    new Color(59, 130, 246),
                    new Color(74, 222, 128),
                    new Color(250, 204, 21),
                    new Color(244, 114, 182)
            };

            int y = 10;

            for (int i = 0; i < values.length; i++) {

                g2.setColor(new Color(203, 213, 225));

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));

                g2.drawString(labels[i], 4, y + barHeight - 5);

                int barWidth = (int) Math.round(
                        available * (values[i] / max)
                );

                g2.setColor(palette[i % palette.length]);

                g2.fillRoundRect(
                        labelWidth,
                        y,
                        Math.max(3, barWidth),
                        barHeight,
                        9,
                        9
                );

                g2.setColor(new Color(226, 232, 240));

                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));

                g2.drawString(
                        String.format("%.1f ms", values[i]),
                        labelWidth + barWidth + 8,
                        y + barHeight - 5
                );

                y += barHeight + gap;
            }

            g2.dispose();
        }
    }
}
