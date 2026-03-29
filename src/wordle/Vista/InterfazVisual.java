package wordle.Vista;

import wordle.Modelo.Dificultad;
import wordle.Modelo.EstadoLetra;
import wordle.Modelo.ResultadoTurno;
import wordle.controlador.ControladorJuego;
import wordle.i18n.Mensajes;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;

public class InterfazVisual extends JFrame implements VistaJuego {
    private static final Color COLOR_VERDE = new Color(106, 170, 100);
    private static final Color COLOR_AMARILLO = new Color(201, 180, 88);
    private static final Color COLOR_GRIS = new Color(120, 124, 126);
    private static final Color COLOR_VACIO = new Color(58, 58, 60);
    private static final Color COLOR_FONDO = new Color(18, 18, 19);
    private static final Color COLOR_PANEL = new Color(28, 28, 30);
    private static final Color COLOR_BORDE = new Color(70, 70, 74);
    private static final Color COLOR_TEXTO = new Color(242, 242, 242);
    private static final int COLUMNAS = 5;

    private ControladorJuego controladorJuego;
    private final JPanel panelIntentos;
    private final JTextField campoPalabra;
    private final JLabel etiquetaInfo;
    private final JLabel etiquetaTiempoActual;
    private final JLabel etiquetaMejorTiempo;
    private final JButton botonEnviar;
    private final JButton botonNuevaPartida;
    private JLabel subtitulo;
    private final JLabel[] etiquetasLeyenda = new JLabel[3];
    private JMenu menuIdioma;
    private JMenu menuDificultad;
    private JRadioButtonMenuItem itemIdiomaEs;
    private JRadioButtonMenuItem itemIdiomaEn;
    private JRadioButtonMenuItem itemIdiomaPt;
    private JRadioButtonMenuItem itemDiffFacil;
    private JRadioButtonMenuItem itemDiffNormal;
    private JRadioButtonMenuItem itemDiffDificil;
    private boolean sincronizandoMenuIdioma;
    private boolean sincronizandoMenuDificultad;
    /** Dificultad de la partida actual (persistida en ~/.wordle_dificultad). */
    private Dificultad dificultadActual;
    private JLabel[][] celdasTablero;
    private Runnable accionNuevaPartida;
    private int maxIntentos = 6;
    /** Intentos ya jugados en la partida actual (para refrescar texto al cambiar idioma). */
    private int intentosMostrados = 0;
    /** Último mejor tiempo mostrado (para re-formatear la etiqueta al cambiar idioma). */
    private Long mejorTiempoMilisCache;
    private Timer timerCronometro;

    public InterfazVisual() {
        dificultadActual = Dificultad.cargarGuardada();

        setTitle(Mensajes.get("window.title"));
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(520, 670);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(COLOR_FONDO);

        setJMenuBar(crearBarraMenus());

        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBackground(COLOR_FONDO);
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(12, 16, 4, 16));

        JLabel titulo = new JLabel("WORDLE", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 32));
        titulo.setForeground(COLOR_TEXTO);

        subtitulo = new JLabel(Mensajes.get("subtitle"), SwingConstants.CENTER);
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitulo.setForeground(new Color(190, 190, 190));

        JPanel centroTitulo = new JPanel(new BorderLayout());
        centroTitulo.setBackground(COLOR_FONDO);
        centroTitulo.add(titulo, BorderLayout.CENTER);
        centroTitulo.add(subtitulo, BorderLayout.SOUTH);

        panelSuperior.add(centroTitulo, BorderLayout.CENTER);
        add(panelSuperior, BorderLayout.NORTH);

        panelIntentos = new JPanel(new GridLayout(maxIntentos, COLUMNAS, 6, 6));
        panelIntentos.setBackground(COLOR_PANEL);
        panelIntentos.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        inicializarTablero();

        JPanel contenedorCentro = new JPanel(new BorderLayout(0, 10));
        contenedorCentro.setBackground(COLOR_FONDO);
        contenedorCentro.setBorder(BorderFactory.createEmptyBorder(4, 16, 0, 16));
        contenedorCentro.add(panelIntentos, BorderLayout.CENTER);
        contenedorCentro.add(crearPanelLeyenda(), BorderLayout.SOUTH);
        add(contenedorCentro, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new BorderLayout(8, 8));
        panelInferior.setBackground(COLOR_FONDO);
        panelInferior.setBorder(BorderFactory.createEmptyBorder(4, 16, 16, 16));

        etiquetaInfo = new JLabel(textoIntentos(0, maxIntentos), SwingConstants.CENTER);
        etiquetaInfo.setFont(new Font("SansSerif", Font.BOLD, 15));
        etiquetaInfo.setForeground(COLOR_TEXTO);
        panelInferior.add(etiquetaInfo, BorderLayout.NORTH);

        campoPalabra = new JTextField();
        campoPalabra.setFont(new Font("SansSerif", Font.BOLD, 18));
        campoPalabra.setMargin(new Insets(8, 10, 8, 10));
        campoPalabra.setHorizontalAlignment(SwingConstants.CENTER);
        campoPalabra.setBackground(new Color(34, 34, 36));
        campoPalabra.setForeground(COLOR_TEXTO);
        campoPalabra.setCaretColor(COLOR_TEXTO);
        campoPalabra.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
        ((AbstractDocument) campoPalabra.getDocument()).setDocumentFilter(new FiltroPalabraCincoLetras());
        panelInferior.add(campoPalabra, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new GridLayout(1, 1, 8, 0));
        panelBotones.setBackground(COLOR_FONDO);
        botonEnviar = new JButton(Mensajes.get("send"));
        aplicarEstiloBoton(botonEnviar, new Color(74, 144, 226));
        botonEnviar.addActionListener(e -> procesarIntento());
        panelBotones.add(botonEnviar);

        botonNuevaPartida = new JButton(Mensajes.get("new_game"));
        aplicarEstiloBoton(botonNuevaPartida, new Color(97, 97, 102));
        botonNuevaPartida.addActionListener(e -> ejecutarNuevaPartida());
        panelInferior.add(panelBotones, BorderLayout.EAST);

        JPanel panelTiempos = new JPanel(new GridLayout(1, 2, 8, 8));
        panelTiempos.setBackground(COLOR_FONDO);
        etiquetaTiempoActual = new JLabel(textoTiempoActual(0), SwingConstants.LEFT);
        etiquetaMejorTiempo = new JLabel(textoMejorTiempo(null), SwingConstants.RIGHT);
        etiquetaTiempoActual.setForeground(COLOR_TEXTO);
        etiquetaMejorTiempo.setForeground(COLOR_TEXTO);
        etiquetaTiempoActual.setFont(new Font("SansSerif", Font.PLAIN, 13));
        etiquetaMejorTiempo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        panelTiempos.add(etiquetaTiempoActual);
        panelTiempos.add(etiquetaMejorTiempo);

        JPanel panelInferiorSur = new JPanel(new BorderLayout(0, 10));
        panelInferiorSur.setBackground(COLOR_FONDO);

        JPanel panelNuevaPartidaCentro = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        panelNuevaPartidaCentro.setBackground(COLOR_FONDO);
        panelNuevaPartidaCentro.add(botonNuevaPartida);
        panelInferiorSur.add(panelNuevaPartidaCentro, BorderLayout.NORTH);
        panelInferiorSur.add(panelTiempos, BorderLayout.CENTER);

        panelInferior.add(panelInferiorSur, BorderLayout.SOUTH);

        campoPalabra.addActionListener(e -> procesarIntento());
        add(panelInferior, BorderLayout.SOUTH);
    }

    private JMenuBar crearBarraMenus() {
        JMenuBar barra = new JMenuBar();
        barra.setBackground(COLOR_FONDO);
        barra.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));

        menuIdioma = new JMenu(Mensajes.get("language"));
        menuIdioma.setForeground(COLOR_TEXTO);

        itemIdiomaEs = new JRadioButtonMenuItem(Mensajes.get("lang_es"));
        itemIdiomaEn = new JRadioButtonMenuItem(Mensajes.get("lang_en"));
        itemIdiomaPt = new JRadioButtonMenuItem(Mensajes.get("lang_pt"));

        ButtonGroup grupoIdioma = new ButtonGroup();
        grupoIdioma.add(itemIdiomaEs);
        grupoIdioma.add(itemIdiomaEn);
        grupoIdioma.add(itemIdiomaPt);

        itemIdiomaEs.addActionListener(e -> {
            if (sincronizandoMenuIdioma) {
                return;
            }
            aplicarIdiomaDesdeMenu("es");
        });
        itemIdiomaEn.addActionListener(e -> {
            if (sincronizandoMenuIdioma) {
                return;
            }
            aplicarIdiomaDesdeMenu("en");
        });
        itemIdiomaPt.addActionListener(e -> {
            if (sincronizandoMenuIdioma) {
                return;
            }
            aplicarIdiomaDesdeMenu("pt");
        });

        menuIdioma.add(itemIdiomaEs);
        menuIdioma.add(itemIdiomaEn);
        menuIdioma.add(itemIdiomaPt);

        menuDificultad = new JMenu(Mensajes.get("difficulty"));
        menuDificultad.setForeground(COLOR_TEXTO);

        itemDiffFacil = new JRadioButtonMenuItem(Mensajes.get("diff_easy"));
        itemDiffNormal = new JRadioButtonMenuItem(Mensajes.get("diff_normal"));
        itemDiffDificil = new JRadioButtonMenuItem(Mensajes.get("diff_hard"));

        ButtonGroup grupoDificultad = new ButtonGroup();
        grupoDificultad.add(itemDiffFacil);
        grupoDificultad.add(itemDiffNormal);
        grupoDificultad.add(itemDiffDificil);

        itemDiffFacil.addActionListener(e -> {
            if (sincronizandoMenuDificultad) {
                return;
            }
            aplicarCambioDificultad(Dificultad.FACIL);
        });
        itemDiffNormal.addActionListener(e -> {
            if (sincronizandoMenuDificultad) {
                return;
            }
            aplicarCambioDificultad(Dificultad.NORMAL);
        });
        itemDiffDificil.addActionListener(e -> {
            if (sincronizandoMenuDificultad) {
                return;
            }
            aplicarCambioDificultad(Dificultad.DIFICIL);
        });

        menuDificultad.add(itemDiffFacil);
        menuDificultad.add(itemDiffNormal);
        menuDificultad.add(itemDiffDificil);

        barra.add(menuIdioma);
        barra.add(Box.createHorizontalGlue());
        barra.add(menuDificultad);

        sincronizarSeleccionMenuIdioma();
        sincronizarSeleccionMenuDificultad();
        return barra;
    }

    private void aplicarIdiomaDesdeMenu(String codigo) {
        Mensajes.setCodigoIdioma(codigo);
        aplicarTextosInterfaz();
    }

    private void sincronizarSeleccionMenuIdioma() {
        sincronizandoMenuIdioma = true;
        switch (Mensajes.getCodigoIdioma()) {
            case "en" -> itemIdiomaEn.setSelected(true);
            case "pt" -> itemIdiomaPt.setSelected(true);
            default -> itemIdiomaEs.setSelected(true);
        }
        sincronizandoMenuIdioma = false;
    }

    private void sincronizarSeleccionMenuDificultad() {
        sincronizandoMenuDificultad = true;
        switch (dificultadActual) {
            case FACIL -> itemDiffFacil.setSelected(true);
            case NORMAL -> itemDiffNormal.setSelected(true);
            case DIFICIL -> itemDiffDificil.setSelected(true);
        }
        sincronizandoMenuDificultad = false;
    }

    private void aplicarCambioDificultad(Dificultad nueva) {
        if (nueva == null || nueva == dificultadActual) {
            return;
        }
        boolean partidaActiva = controladorJuego != null && !controladorJuego.partidaTerminada();
        boolean hayProgreso = intentosMostrados > 0;
        if (partidaActiva && hayProgreso) {
            int opcion = JOptionPane.showConfirmDialog(
                    this,
                    Mensajes.get("confirm_diff_message"),
                    Mensajes.get("confirm_diff_title"),
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );
            if (opcion != JOptionPane.YES_OPTION) {
                sincronizarSeleccionMenuDificultad();
                return;
            }
        }
        dificultadActual = nueva;
        nueva.guardar();
        if (accionNuevaPartida != null) {
            accionNuevaPartida.run();
        }
    }

    /**
     * Dificultad actual (listas de palabras e intentos máximos).
     */
    public Dificultad getDificultadSeleccionada() {
        return dificultadActual;
    }

    private String textoTiempoActual(long milis) {
        return String.format(Mensajes.get("time_label"), formatearTiempo(milis));
    }

    private String textoMejorTiempo(Long milis) {
        if (milis == null) {
            return String.format(Mensajes.get("best_label"), Mensajes.get("best_none"));
        }
        return String.format(Mensajes.get("best_label"), formatearTiempo(milis));
    }

    /**
     * Actualiza textos traducibles (idioma) sin reiniciar la partida.
     */
    private void aplicarTextosInterfaz() {
        setTitle(Mensajes.get("window.title"));
        subtitulo.setText(Mensajes.get("subtitle"));
        if (menuIdioma != null) {
            menuIdioma.setText(Mensajes.get("language"));
        }
        if (menuDificultad != null) {
            menuDificultad.setText(Mensajes.get("difficulty"));
        }
        /* Dificultad: textos según idioma activo (actualizar antes que el menú Idioma). */
        if (itemDiffFacil != null) {
            itemDiffFacil.setText(Mensajes.get("diff_easy"));
            itemDiffNormal.setText(Mensajes.get("diff_normal"));
            itemDiffDificil.setText(Mensajes.get("diff_hard"));
            sincronizarSeleccionMenuDificultad();
        }
        if (itemIdiomaEs != null) {
            itemIdiomaEs.setText(Mensajes.get("lang_es"));
            itemIdiomaEn.setText(Mensajes.get("lang_en"));
            itemIdiomaPt.setText(Mensajes.get("lang_pt"));
            sincronizarSeleccionMenuIdioma();
        }
        botonEnviar.setText(Mensajes.get("send"));
        botonNuevaPartida.setText(Mensajes.get("new_game"));
        if (etiquetasLeyenda[0] != null) {
            etiquetasLeyenda[0].setText(Mensajes.get("legend_correct"));
            etiquetasLeyenda[1].setText(Mensajes.get("legend_present"));
            etiquetasLeyenda[2].setText(Mensajes.get("legend_absent"));
        }
        if (controladorJuego != null && controladorJuego.partidaTerminada()) {
            etiquetaInfo.setText(controladorJuego.ganoLaPartida()
                    ? Mensajes.get("status_won")
                    : Mensajes.get("status_lost"));
        } else {
            etiquetaInfo.setText(textoIntentos(intentosMostrados, maxIntentos));
        }
        if (controladorJuego != null) {
            actualizarTiempoActual(controladorJuego.obtenerTiempoActualMilis());
        } else {
            actualizarTiempoActual(0);
        }
        /* Reaplicar prefijo Mejor/Best/Melhor según idioma actual */
        etiquetaMejorTiempo.setText(textoMejorTiempo(mejorTiempoMilisCache));
    }

    private void iniciarCronometro() {
        detenerCronometro();
        timerCronometro = new Timer(50, e -> {
            if (controladorJuego != null) {
                actualizarTiempoActual(controladorJuego.obtenerTiempoActualMilis());
            }
        });
        timerCronometro.start();
    }

    private void detenerCronometro() {
        if (timerCronometro != null) {
            timerCronometro.stop();
            timerCronometro = null;
        }
    }

    public void mostrar() {
        setVisible(true);
        campoPalabra.requestFocusInWindow();
    }

    public void setControladorJuego(ControladorJuego controladorJuego) {
        this.controladorJuego = controladorJuego;
    }

    public void setAccionNuevaPartida(Runnable accionNuevaPartida) {
        this.accionNuevaPartida = accionNuevaPartida;
    }

    private void procesarIntento() {
        if (controladorJuego == null) {
            return;
        }
        controladorJuego.procesarIntento(campoPalabra.getText());
    }

    private String textoIntentos(int intentosUsados, int maxIntentos) {
        int siguienteIntento = Math.min(intentosUsados + 1, maxIntentos);
        return String.format(Mensajes.get("attempt"), siguienteIntento, maxIntentos);
    }

    private void agregarFilaIntento(ResultadoTurno turno) {
        String palabra = turno.resultadoAdivinanza().adivinanza();
        EstadoLetra[] estados = turno.resultadoAdivinanza().estados();
        int fila = turno.indiceIntento();
        if (fila < 0 || fila >= celdasTablero.length) return;

        for (int i = 0; i < COLUMNAS; i++) {
            JLabel casilla = celdasTablero[fila][i];
            casilla.setText(String.valueOf(palabra.charAt(i)));
            casilla.setBackground(colorPorEstado(estados[i]));
        }
        panelIntentos.repaint();
    }

    private Color colorPorEstado(EstadoLetra estado) {
        return switch (estado) {
            case VERDE -> COLOR_VERDE;
            case AMARILLO -> COLOR_AMARILLO;
            case GRIS -> COLOR_GRIS;
        };
    }

    public static void iniciar(InterfazVisual vista, ControladorJuego controlador) {
        SwingUtilities.invokeLater(() -> {
            vista.setControladorJuego(controlador);
            vista.mostrar();
            controlador.iniciarJuego();
        });
    }

    @Override
    public void mostrarEstadoInicial(int maxIntentos, Long mejorTiempoMilis) {
        this.maxIntentos = maxIntentos;
        this.intentosMostrados = 0;
        inicializarTablero();
        campoPalabra.setEnabled(true);
        campoPalabra.setVisible(true);
        botonEnviar.setEnabled(true);
        botonEnviar.setVisible(true);
        campoPalabra.setText("");
        etiquetaInfo.setText(textoIntentos(0, this.maxIntentos));
        actualizarTiempoActual(0);
        actualizarMejorTiempo(mejorTiempoMilis);
        iniciarCronometro();
        campoPalabra.requestFocusInWindow();
    }

    @Override
    public void mostrarResultadoTurno(ResultadoTurno turno, int intentosUsados, int maxIntentos) {
        this.intentosMostrados = intentosUsados;
        agregarFilaIntento(turno);
        campoPalabra.setText("");
        etiquetaInfo.setText(textoIntentos(intentosUsados, maxIntentos));
        campoPalabra.requestFocusInWindow();
    }

    @Override
    public void mostrarErrorValidacion(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, Mensajes.get("invalid_title"), JOptionPane.WARNING_MESSAGE);
        campoPalabra.requestFocusInWindow();
    }

    @Override
    public void mostrarMensajeVictoria(int intentosUsados, long tiempoActualMilis, Long mejorTiempoMilis) {
        etiquetaInfo.setText(Mensajes.get("status_won"));
        long mejor = mejorTiempoMilis == null ? tiempoActualMilis : mejorTiempoMilis;
        String mensaje = String.format(Mensajes.get("win_dialog"),
                intentosUsados,
                formatearTiempo(tiempoActualMilis),
                formatearTiempo(mejor));
        JOptionPane.showMessageDialog(this, mensaje);
    }

    @Override
    public void mostrarMensajeDerrota(String palabraSecreta) {
        etiquetaInfo.setText(Mensajes.get("status_lost"));
        JOptionPane.showMessageDialog(this, String.format(Mensajes.get("lose_dialog"), palabraSecreta));
    }

    @Override
    public void actualizarTiempoActual(long tiempoMilis) {
        etiquetaTiempoActual.setText(textoTiempoActual(tiempoMilis));
    }

    @Override
    public void actualizarMejorTiempo(Long mejorTiempoMilis) {
        this.mejorTiempoMilisCache = mejorTiempoMilis;
        etiquetaMejorTiempo.setText(textoMejorTiempo(mejorTiempoMilis));
    }

    @Override
    public void deshabilitarEntrada() {
        if (controladorJuego != null) {
            actualizarTiempoActual(controladorJuego.obtenerTiempoActualMilis());
        }
        detenerCronometro();
        campoPalabra.setEnabled(false);
        campoPalabra.setVisible(false);
        botonEnviar.setEnabled(false);
        botonEnviar.setVisible(false);
    }

    private void ejecutarNuevaPartida() {
        if (accionNuevaPartida == null) {
            return;
        }
        int opcion = JOptionPane.showConfirmDialog(
                this,
                Mensajes.get("confirm_new_message"),
                Mensajes.get("confirm_new_title"),
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (opcion != JOptionPane.YES_OPTION) {
            campoPalabra.requestFocusInWindow();
            return;
        }
        accionNuevaPartida.run();
    }

    private void inicializarTablero() {
        panelIntentos.removeAll();
        celdasTablero = new JLabel[maxIntentos][COLUMNAS];
        panelIntentos.setLayout(new GridLayout(maxIntentos, COLUMNAS, 6, 6));

        for (int fila = 0; fila < maxIntentos; fila++) {
            for (int col = 0; col < COLUMNAS; col++) {
                JLabel casilla = new JLabel("", SwingConstants.CENTER);
                casilla.setOpaque(true);
                casilla.setForeground(Color.WHITE);
                casilla.setFont(new Font("SansSerif", Font.BOLD, 20));
                casilla.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
                casilla.setBackground(COLOR_VACIO);
                celdasTablero[fila][col] = casilla;
                panelIntentos.add(casilla);
            }
        }
        panelIntentos.revalidate();
        panelIntentos.repaint();
    }

    private String formatearTiempo(long milisTotales) {
        long minutos = milisTotales / 60000;
        long segundos = (milisTotales % 60000) / 1000;
        long milis = milisTotales % 1000;
        return String.format("%02d:%02d.%03d", minutos, segundos, milis);
    }

    private JPanel crearPanelLeyenda() {
        JPanel leyenda = new JPanel(new GridLayout(1, 3, 8, 0));
        leyenda.setBackground(COLOR_FONDO);
        leyenda.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
        etiquetasLeyenda[0] = crearEtiquetaLeyenda(Mensajes.get("legend_correct"), COLOR_VERDE);
        etiquetasLeyenda[1] = crearEtiquetaLeyenda(Mensajes.get("legend_present"), COLOR_AMARILLO);
        etiquetasLeyenda[2] = crearEtiquetaLeyenda(Mensajes.get("legend_absent"), COLOR_GRIS);
        leyenda.add(etiquetasLeyenda[0]);
        leyenda.add(etiquetasLeyenda[1]);
        leyenda.add(etiquetasLeyenda[2]);
        return leyenda;
    }

    private JLabel crearEtiquetaLeyenda(String texto, Color colorFondo) {
        JLabel etiqueta = new JLabel(texto, SwingConstants.CENTER);
        etiqueta.setOpaque(true);
        etiqueta.setBackground(colorFondo);
        etiqueta.setForeground(Color.WHITE);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 12));
        etiqueta.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
        return etiqueta;
    }

    private void aplicarEstiloBoton(JButton boton, Color colorFondo) {
        boton.setBackground(colorFondo);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        boton.setFont(new Font("SansSerif", Font.BOLD, 13));
    }

    private static class FiltroPalabraCincoLetras extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
            if (string == null) return;
            String nuevoTexto = construirNuevoTexto(fb, offset, 0, string);
            if (esValido(nuevoTexto)) {
                super.insertString(fb, offset, string.toUpperCase(), attr);
            }
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
            if (text == null) {
                super.replace(fb, offset, length, null, attrs);
                return;
            }
            String nuevoTexto = construirNuevoTexto(fb, offset, length, text);
            if (esValido(nuevoTexto)) {
                super.replace(fb, offset, length, text.toUpperCase(), attrs);
            }
        }

        private String construirNuevoTexto(FilterBypass fb, int offset, int length, String text) throws BadLocationException {
            String actual = fb.getDocument().getText(0, fb.getDocument().getLength());
            StringBuilder sb = new StringBuilder(actual);
            sb.replace(offset, offset + length, text);
            return sb.toString().toUpperCase();
        }

        private boolean esValido(String texto) {
            if (texto.length() > 5) return false;
            for (int i = 0; i < texto.length(); i++) {
                char c = texto.charAt(i);
                if (c < 'A' || c > 'Z') return false;
            }
            return true;
        }
    }
}

