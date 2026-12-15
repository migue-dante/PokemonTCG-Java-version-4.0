package com.pokemonJavaTCG.view.dialogs;

import com.pokemonJavaTCG.util.ResourceManager;
import com.pokemonJavaTCG.view.PrincipalWindows;
import com.pokemonJavaTCG.view.BattleBackgroundManager;
import com.pokemonJavaTCG.view.ThemeManager;
import com.pokemonJavaTCG.view.audio.AudioManager;
import com.pokemonJavaTCG.view.components.RoundedPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.List;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

public class SettingsDialog extends JDialog {

    private static final String SOUND_ICON_PATH = "/images/windowsAccessories/sound.png";
    private static final String MUTE_ICON_PATH = "/images/windowsAccessories/mute.png";

    private static final Color COLOR_OUTER_BLUE = new Color(14, 76, 117);
    private static final Color COLOR_CARD_GRAY = new Color(208, 214, 222);
    private static final Color COLOR_PILL = new Color(102, 134, 155);
    private static final Color COLOR_PILL_ACTIVE = new Color(75, 108, 130);

    private static final String CARD_IMAGE = "IMAGE";
    private static final String CARD_SOUND = "SOUND";

    private JPanel contentCardsPanel;
    private CardLayout contentCardLayout;

    private RoundedPanel imageTabButton;
    private RoundedPanel soundTabButton;

    private ImageIcon soundIcon;
    private ImageIcon muteIcon;

    private JLabel musicIconLabel;
    private JLabel effectsIconLabel;
    private JLabel masterIconLabel;

    public SettingsDialog(JFrame owner) {
        super(owner, true);
        this.soundIcon = ResourceManager.loadStretchedIcon(SOUND_ICON_PATH, 24, 24);
        this.muteIcon = ResourceManager.loadStretchedIcon(MUTE_ICON_PATH, 24, 24);
        initComponents();
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        setUndecorated(true);
        setSize(540, 340);
        setLayout(null);
        GraphicsDevice device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        if (device.isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT)
                && getGraphicsConfiguration() != null
                && getGraphicsConfiguration().isTranslucencyCapable()) {
            setBackground(new Color(0, 0, 0, 0));
        } else {
            setBackground(COLOR_OUTER_BLUE);
        }

        // Contenedor principal azul
        RoundedPanel outerPanel = new RoundedPanel(30, COLOR_OUTER_BLUE);
        outerPanel.setLayout(null);
        outerPanel.setBounds(0, 0, 540, 340);
        add(outerPanel);

        // Boton cerrar (x)
        final RoundedPanel closeButtonPanel = new RoundedPanel(10, Color.WHITE);
        closeButtonPanel.setLayout(new BorderLayout());
        closeButtonPanel.setBounds(504, 10, 26, 26);
        closeButtonPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel closeLabel = new JLabel("X", SwingConstants.CENTER);
        closeLabel.setVerticalAlignment(SwingConstants.CENTER);
        closeLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        closeLabel.setForeground(Color.BLACK);
        closeButtonPanel.add(closeLabel, BorderLayout.CENTER);

        closeButtonPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                closeLabel.setForeground(new Color(220, 53, 69));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                closeLabel.setForeground(Color.BLACK);
            }
        });
        outerPanel.add(closeButtonPanel);

        // Panel lateral izquierdo (pestanas)
        RoundedPanel leftPanel = new RoundedPanel(28, COLOR_CARD_GRAY);
        leftPanel.setLayout(null);
        leftPanel.setBounds(18, 36, 160, 286);
        outerPanel.add(leftPanel);

        RoundedPanel titlePill = createPillLabel("Configuraciones", 14, COLOR_PILL);
        titlePill.setBounds(12, 16, 136, 36);
        leftPanel.add(titlePill);

        imageTabButton = createTabButton("Imagen", CARD_IMAGE);
        imageTabButton.setBounds(12, 76, 136, 38);
        leftPanel.add(imageTabButton);

        soundTabButton = createTabButton("Sonido", CARD_SOUND);
        soundTabButton.setBounds(12, 126, 136, 38);
        leftPanel.add(soundTabButton);

        // Panel derecho (contenido intercambiable)
        RoundedPanel rightContainer = new RoundedPanel(28, COLOR_CARD_GRAY);
        rightContainer.setLayout(new BorderLayout());
        rightContainer.setBounds(190, 36, 332, 286);
        outerPanel.add(rightContainer);

        contentCardLayout = new CardLayout();
        contentCardsPanel = new JPanel(contentCardLayout);
        contentCardsPanel.setOpaque(false);
        contentCardsPanel.add(buildImagePanel(), CARD_IMAGE);
        contentCardsPanel.add(buildSoundPanel(), CARD_SOUND);
        rightContainer.add(contentCardsPanel, BorderLayout.CENTER);

        showTab(CARD_IMAGE);
    }

    // Pestana de imagen
    private JPanel buildImagePanel() {
        JPanel panel = new JPanel(null);
        panel.setOpaque(false);

        RoundedPanel headerPill = createPillLabel("Imagen", 15, COLOR_PILL);
        headerPill.setBounds(16, 16, 150, 36);
        panel.add(headerPill);

        JLabel fullScreenLabel = new JLabel("Pantalla completa");
        fullScreenLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        fullScreenLabel.setBounds(24, 92, 160, 28);
        panel.add(fullScreenLabel);

        final JCheckBox fullScreenCheck = new JCheckBox();
        fullScreenCheck.setOpaque(false);
        fullScreenCheck.setFocusPainted(false);
        fullScreenCheck.setCursor(new Cursor(Cursor.HAND_CURSOR));
        fullScreenCheck.setSelected(ThemeManager.getInstance().isFullScreenEnabled());
        fullScreenCheck.setBounds(190, 94, 28, 24);
        fullScreenCheck.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (getOwner() instanceof PrincipalWindows) {
                    PrincipalWindows mainWindow = (PrincipalWindows) getOwner();
                    mainWindow.setFullScreenMode(fullScreenCheck.isSelected());
                    setLocationRelativeTo(mainWindow);
                }
            }
        });
        panel.add(fullScreenCheck);

        JLabel themeLabel = new JLabel("Tema");
        themeLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        themeLabel.setBounds(24, 146, 65, 28);
        panel.add(themeLabel);

        final JComboBox<String> themeCombo = new JComboBox<>(ThemeManager.getInstance().getAvailableThemes());
        themeCombo.setFont(new Font("SansSerif", Font.BOLD, 12));
        themeCombo.setBackground(Color.WHITE);
        themeCombo.setSelectedItem(ThemeManager.getInstance().getCurrentThemeName());
        themeCombo.setBounds(95, 146, 210, 30);
        themeCombo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selected = (String) themeCombo.getSelectedItem();
                if (selected != null) {
                    ThemeManager.getInstance().setTheme(selected);
                }
            }
        });
        panel.add(themeCombo);

        JLabel backgroundLabel = new JLabel("Fondo de batalla");
        backgroundLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        backgroundLabel.setBounds(24, 195, 220, 25);
        panel.add(backgroundLabel);

        BattleBackgroundManager backgrounds = BattleBackgroundManager.getInstance();
        final JComboBox<String> backgroundCombo = new JComboBox<>();
        backgroundCombo.setFont(new Font("SansSerif", Font.BOLD, 12));
        backgroundCombo.setBackground(Color.WHITE);
        backgroundCombo.setBounds(24, 226, 280, 30);
        backgroundCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                String name = value == null ? "Selecciona un fondo" : value.toString();
                name = name.substring(name.lastIndexOf('/') + 1).replace('_', ' ');
                return super.getListCellRendererComponent(list, name, index, selected, focus);
            }
        });
        try {
            List<String> options = backgrounds.getAvailableBackgrounds();
            for (String option : options) {
                backgroundCombo.addItem(option);
            }
            if (options.isEmpty()) {
                backgroundCombo.setEnabled(false);
                backgroundCombo.setToolTipText("No se encontraron imágenes de fondo.");
                JLabel emptyLabel = new JLabel("No se encontraron imágenes de fondo.");
                emptyLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
                emptyLabel.setBounds(24, 258, 280, 18);
                panel.add(emptyLabel);
            } else {
                if (options.contains(backgrounds.getCurrentPath())) {
                    backgroundCombo.setSelectedItem(backgrounds.getCurrentPath());
                } else {
                    backgroundCombo.setSelectedIndex(-1);
                }
            }
        } catch (IOException exception) {
            backgroundCombo.setEnabled(false);
            JOptionPane.showMessageDialog(this, "No se pudieron cargar los fondos: " + exception.getMessage(),
                    "Configuraciones", JOptionPane.WARNING_MESSAGE);
        }
        backgroundCombo.addActionListener(e -> {
            String selected = (String) backgroundCombo.getSelectedItem();
            if (selected == null || selected.equals(backgrounds.getCurrentPath())) {
                return;
            }
            try {
                backgrounds.setBackground(selected);
            } catch (IOException exception) {
                JOptionPane.showMessageDialog(this, exception.getMessage(), "Fondo de batalla",
                        JOptionPane.WARNING_MESSAGE);
                int previousIndex = -1;
                for (int i = 0; i < backgroundCombo.getItemCount(); i++) {
                    if (backgroundCombo.getItemAt(i).equals(backgrounds.getCurrentPath())) {
                        previousIndex = i;
                        break;
                    }
                }
                backgroundCombo.setSelectedIndex(previousIndex);
            }
        });
        panel.add(backgroundCombo);

        return panel;
    }

    // Pestana de sonido
    private JPanel buildSoundPanel() {
        JPanel panel = new JPanel(null);
        panel.setOpaque(false);

        final AudioManager audio = AudioManager.getInstance();

        RoundedPanel headerPill = createPillLabel("Sonido", 15, COLOR_PILL);
        headerPill.setBounds(16, 16, 150, 36);
        panel.add(headerPill);

        // Fila Musica
        musicIconLabel = createAudioRow(panel, "Música", 92, audio.getMusicVolume(), new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                JSlider slider = (JSlider) e.getSource();
                int value = slider.getValue();
                if (value > 0 && audio.isMusicMuted()) {
                    audio.setMusicMuted(false);
                }
                audio.setMusicVolume(value);
                refreshAudioIcons();
            }
        }, new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                audio.setMusicMuted(!audio.isMusicMuted());
                refreshAudioIcons();
            }
        });

        // Fila Gritos
        effectsIconLabel = createAudioRow(panel, "Gritos", 146, audio.getEffectsVolume(), new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                JSlider slider = (JSlider) e.getSource();
                int value = slider.getValue();
                if (value > 0 && audio.isEffectsMuted()) {
                    audio.setEffectsMuted(false);
                }
                audio.setEffectsVolume(value);
                refreshAudioIcons();
            }
        }, new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                audio.setEffectsMuted(!audio.isEffectsMuted());
                refreshAudioIcons();
            }
        });

        // Fila Master
        masterIconLabel = createAudioRow(panel, "Master", 200, audio.getMasterVolume(), new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                JSlider slider = (JSlider) e.getSource();
                int value = slider.getValue();
                if (value > 0 && audio.isMasterMuted()) {
                    audio.setMasterMuted(false);
                }
                audio.setMasterVolume(value);
                refreshAudioIcons();
            }
        }, new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                audio.setMasterMuted(!audio.isMasterMuted());
                refreshAudioIcons();
            }
        });

        refreshAudioIcons();
        return panel;
    }

    private JLabel createAudioRow(JPanel parent, String text, int y, int initialValue,
            ChangeListener sliderListener, MouseAdapter iconClickListener) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        label.setBounds(20, y, 70, 28);
        parent.add(label);

        JSlider slider = new JSlider(0, 100, initialValue);
        slider.setOpaque(false);
        slider.setFocusable(false);
        slider.setCursor(new Cursor(Cursor.HAND_CURSOR));
        slider.setBounds(92, y, 180, 28);
        slider.addChangeListener(sliderListener);
        parent.add(slider);

        JLabel iconLabel = new JLabel("", SwingConstants.CENTER);
        iconLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        iconLabel.setBounds(282, y, 28, 28);
        iconLabel.addMouseListener(iconClickListener);
        parent.add(iconLabel);

        return iconLabel;
    }

    private void refreshAudioIcons() {
        AudioManager audio = AudioManager.getInstance();

        boolean masterSilenced = audio.isMasterMuted() || audio.getMasterVolume() == 0;
        boolean musicSilenced = masterSilenced || audio.isMusicMuted() || audio.getMusicVolume() == 0;
        boolean effectsSilenced = masterSilenced || audio.isEffectsMuted() || audio.getEffectsVolume() == 0;

        applySoundIcon(musicIconLabel, musicSilenced);
        applySoundIcon(effectsIconLabel, effectsSilenced);
        applySoundIcon(masterIconLabel, masterSilenced);
    }

    private void applySoundIcon(JLabel label, boolean isMuted) {
        if (label == null) {
            return;
        }
        if (isMuted) {
            label.setIcon(muteIcon);
        } else {
            label.setIcon(soundIcon);
        }
    }

    private RoundedPanel createPillLabel(String text, int fontSize, Color bgColor) {
        RoundedPanel pill = new RoundedPanel(30, bgColor);
        pill.setLayout(new BorderLayout());
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("SansSerif", Font.BOLD, fontSize));
        lbl.setForeground(Color.BLACK);
        pill.add(lbl, BorderLayout.CENTER);
        return pill;
    }

    private RoundedPanel createTabButton(String text, final String targetCard) {
        RoundedPanel button = createPillLabel(text, 16, COLOR_PILL);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showTab(targetCard);
            }
        });
        return button;
    }

    private void showTab(String cardName) {
        contentCardLayout.show(contentCardsPanel, cardName);
        if (cardName.equals(CARD_IMAGE)) {
            imageTabButton.setBackground(COLOR_PILL_ACTIVE);
            soundTabButton.setBackground(COLOR_PILL);
        } else {
            imageTabButton.setBackground(COLOR_PILL);
            soundTabButton.setBackground(COLOR_PILL_ACTIVE);
        }
        repaint();
    }

}