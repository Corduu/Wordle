package wordle.ui;

import wordle.core.EstadoJuego;
import wordle.core.EstadoLetra;
import wordle.core.ResultadoTurno;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

public class InterfazVisual extends JFrame {
    private static final Color COLOR_VERDE = new Color(106, 170, 100);
    private static final Color COLOR_AMARILLO = new Color(201, 180, 88);
    private static final Color COLOR_GRIS = new Color(120, 124, 126);

    private final EstadoJuego estadoJuego;
    private final JPanel panelIntentos;
    private final JTextField campoPalabra;
    private final JLabel etiquetaInfo;

    public InterfazVisual(EstadoJuego estadoJuego) {
        this.estadoJuego = estadoJuego;

        setTitle("Wordle - Interfaz Visual");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(460, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel titulo = new JLabel("WORDLE", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 26));
        add(titulo, BorderLayout.NORTH);

        panelIntentos = new JPanel();
        panelIntentos.setLayout(new BoxLayout(panelIntentos, BoxLayout.Y_AXIS));
        panelIntentos.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        add(panelIntentos, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new BorderLayout(8, 8));
        panelInferior.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));

        etiquetaInfo = new JLabel(textoIntentos(), SwingConstants.CENTER);
        etiquetaInfo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        panelInferior.add(etiquetaInfo, BorderLayout.NORTH);

        campoPalabra = new JTextField();
        campoPalabra.setFont(new Font("SansSerif", Font.PLAIN, 16));
        panelInferior.add(campoPalabra, BorderLayout.CENTER);

        JButton botonEnviar = new JButton("Enviar");
        botonEnviar.addActionListener(e -> procesarIntento());
        panelInferior.add(botonEnviar, BorderLayout.EAST);

        campoPalabra.addActionListener(e -> procesarIntento());
        add(panelInferior, BorderLayout.SOUTH);
    }

    public void mostrar() {
        setVisible(true);
        campoPalabra.requestFocusInWindow();
    }

    private void procesarIntento() {
        if (estadoJuego.estaFinalizado()) return;

        String entrada = campoPalabra.getText();
        try {
            ResultadoTurno turno = estadoJuego.intentar(entrada);
            agregarFilaIntento(turno);
            campoPalabra.setText("");
            etiquetaInfo.setText(textoIntentos());

            if (turno.gano()) {
                campoPalabra.setEnabled(false);
                JOptionPane.showMessageDialog(this, "Ganaste. Felicitaciones.");
            } else if (turno.perdi()) {
                campoPalabra.setEnabled(false);
                JOptionPane.showMessageDialog(this, "Perdiste. La palabra secreta era: " + estadoJuego.obtenerPalabraSecretaParaDebug());
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Entrada inválida", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String textoIntentos() {
        return "Intento " + (estadoJuego.obtenerIntentosUsados() + 1) + "/" + estadoJuego.obtenerMaxIntentos();
    }

    private void agregarFilaIntento(ResultadoTurno turno) {
        String palabra = turno.resultadoAdivinanza().adivinanza();
        EstadoLetra[] estados = turno.resultadoAdivinanza().estados();

        JPanel fila = new JPanel(new GridLayout(1, 5, 6, 6));
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        for (int i = 0; i < 5; i++) {
            JLabel casilla = new JLabel(String.valueOf(palabra.charAt(i)), SwingConstants.CENTER);
            casilla.setOpaque(true);
            casilla.setForeground(Color.WHITE);
            casilla.setFont(new Font("SansSerif", Font.BOLD, 20));
            casilla.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
            casilla.setBackground(colorPorEstado(estados[i]));
            fila.add(casilla);
        }

        panelIntentos.add(fila);
        panelIntentos.add(Box.createVerticalStrut(8));
        panelIntentos.revalidate();
        panelIntentos.repaint();
    }

    private Color colorPorEstado(EstadoLetra estado) {
        return switch (estado) {
            case VERDE -> COLOR_VERDE;
            case AMARILLO -> COLOR_AMARILLO;
            case GRIS -> COLOR_GRIS;
        };
    }

    public static void iniciar(EstadoJuego estadoJuego) {
        SwingUtilities.invokeLater(() -> new InterfazVisual(estadoJuego).mostrar());
    }
}

