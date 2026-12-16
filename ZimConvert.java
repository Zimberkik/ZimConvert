import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.image.BufferedImage;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ZimConvert extends JFrame {

    private static final Color BG = new Color(0x2B, 0x2D, 0x32);
    private static final Color PANEL = new Color(0x3A, 0x3D, 0x44);
    private static final Color HOVER = new Color(0x4A, 0x4F, 0x59);
    private static final Color LINE = new Color(0x8E, 0x93, 0x9C);
    private static final Color TEXT = new Color(0xED, 0xEF, 0xF2);
    private static final Color MUTED = new Color(0xB3, 0xB9, 0xC3);
    private static final Color TITLE = new Color(0xC9, 0xA3, 0xE8);
    private static final Color BLUE = new Color(0x7F, 0xB8, 0xE0);
    private static final Color GREEN = new Color(0x9B, 0xD7, 0x9A);
    private static final Color ORANGE = new Color(0xC9, 0x80, 0x3A);
    private static final Color RED_BTN = new Color(0x8E, 0x44, 0x44);
    private static final Color GRAY_BTN = new Color(0x42, 0x46, 0x4E);
    private static final Color WHITE = Color.WHITE;

    private static final String[] TITLES = {"Video", "Audio", "Photo", "Video → Audio", "Audio → Video"};

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final TabButton[] tabs = new TabButton[TITLES.length];
    private final List<ConvertCard> cardList = new ArrayList<>();
    private int activeIndex = 0;

    public static void main(String[] args) {
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> reportCrash(e));
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new ZimConvert().setVisible(true));
    }

    public ZimConvert() {
        super("ZimConvert");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setSize(700, 580);
        setLocationRelativeTo(null);

        java.net.URL iconUrl = ZimConvert.class.getResource("/icon.png");
        if (iconUrl != null) {
            setIconImage(Toolkit.getDefaultToolkit().getImage(iconUrl));
        }

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildCards(), BorderLayout.CENTER);

        setContentPane(root);
        root.setTransferHandler(new TransferHandler() {
            @Override
            public boolean canImport(TransferSupport support) {
                return !guideOpen && support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
            }

            @Override
            public boolean importData(TransferSupport support) {
                try {
                    Object data = support.getTransferable()
                            .getTransferData(DataFlavor.javaFileListFlavor);
                    if (data instanceof List && !cardList.isEmpty()) {
                        for (Object o : (List<?>) data) {
                            if (o instanceof File) {
                                cardList.get(activeIndex).acceptDrop((File) o);
                                return true;
                            }
                        }
                    }
                } catch (Exception ignored) {
                }
                return false;
            }
        });
        getRootPane().setBorder(BorderFactory.createLineBorder(LINE, 2));

        clickBlockPane = new JPanel();
        clickBlockPane.setOpaque(false);
        clickBlockPane.addMouseListener(new MouseAdapter() {});
        clickBlockPane.addMouseMotionListener(new MouseAdapter() {});
        clickBlockPane.addMouseWheelListener(e -> e.consume());
        setGlassPane(clickBlockPane);
        clickBlockPane.setVisible(false);

        selectTab(0);
    }

    private JPanel buildHeader() {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(BG);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setBackground(BG);
        titleRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel title = label("ZimConvert", TITLE, 16, true);
        JLabel sub = label("video  •  audio  •  photo", MUTED, 11, false);

        titleRow.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setBackground(BG);
        right.add(sub);

        JButton info = new InfoButton();
        info.addActionListener(e -> showGuide());
        right.add(info);

        titleRow.add(right, BorderLayout.EAST);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bar.setBackground(BG);
        bar.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        for (int i = 0; i < TITLES.length; i++) {
            final int idx = i;
            TabButton tb = new TabButton(TITLES[i]);
            tb.addActionListener(e -> selectTab(idx));
            tabs[i] = tb;
            bar.add(tb);
        }

        box.add(titleRow);
        box.add(bar);
        return box;
    }

    private JPanel buildCards() {
        cards.setBackground(BG);
        cards.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));

        cards.add(new ConvertCard("Video", "Video files",
                new String[]{"mp4", "mkv", "mov", "webm", "avi", "m4v", "flv"},
                new String[]{"MP4", "MKV", "MOV", "WEBM", "AVI"},
                new String[]{"H.264", "H.265"},
                new String[]{"High", "Medium", "Low"},
                new String[]{"Auto", "8 Mbps", "4 Mbps", "2 Mbps"}, null), "Video");

        cards.add(new ConvertCard("Audio", "Audio files",
                new String[]{"mp3", "wav", "m4a", "aac", "ogg", "flac", "opus"},
                new String[]{"MP3", "M4A", "WAV", "OGG", "FLAC"},
                null,
                new String[]{"High", "Medium", "Low"},
                new String[]{"320 kbps", "192 kbps", "128 kbps"}, null), "Audio");

        cards.add(new ConvertCard("Photo", "Images",
                new String[]{"png", "jpg", "jpeg", "bmp", "gif", "webp", "tif", "tiff"},
                new String[]{"PNG", "JPG", "WEBP", "BMP"},
                null,
                new String[]{"High", "Medium", "Low"},
                null, null), "Photo");

        cards.add(new ConvertCard("Extract", "Video files",
                new String[]{"mp4", "mkv", "mov", "webm", "avi", "m4v", "flv", "ts", "wmv", "mpg", "mpeg"},
                new String[]{"MP3", "M4A", "WAV", "OGG", "FLAC"},
                null,
                null,
                new String[]{"320 kbps", "192 kbps", "128 kbps"}, null), "Video → Audio");

        cards.add(new ConvertCard("AudioVideo", "Audio files",
                new String[]{"mp3", "wav", "m4a", "aac", "ogg", "flac", "opus"},
                new String[]{"MP4", "MKV"},
                null,
                new String[]{"High", "Medium", "Low"},
                new String[]{"320 kbps", "192 kbps", "128 kbps"},
                new String[]{"Black (empty)", "Gray + note"}), "Audio → Video");

        for (Component c : cards.getComponents()) {
            if (c instanceof ConvertCard) {
                cardList.add((ConvertCard) c);
            }
        }

        return cards;
    }

    private void selectTab(int idx) {
        activeIndex = idx;
        cardLayout.show(cards, TITLES[idx]);
        for (int i = 0; i < tabs.length; i++) {
            tabs[i].setActive(i == idx);
        }
    }

    private JLabel label(String text, Color color, int size, boolean bold) {
        JLabel l = new JLabel(text);
        l.setForeground(color);
        l.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size));
        return l;
    }

    class ConvertCard extends JPanel {
        private final JLabel fileLabel;
        private final JLabel status;
        private final JLabel codecInfo;
        private final Dropdown formatDd, codecDd, qualityDd, bitrateDd, bgDd;
        private final String kind;
        private final String[] exts;
        private File file;
        private File lastOutput;
        private volatile boolean cancelled;

        ConvertCard(String kind, String filterDesc, String[] exts,
                    String[] formats, String[] codecs, String[] qualities, String[] bitrates,
                    String[] backgrounds) {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBackground(BG);
            setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

            this.kind = kind;
            this.exts = exts;

            setTransferHandler(new TransferHandler() {
                @Override
                public boolean canImport(TransferSupport support) {
                    return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
                }

                @Override
                public boolean importData(TransferSupport support) {
                    try {
                        Object data = support.getTransferable()
                                .getTransferData(DataFlavor.javaFileListFlavor);
                        if (data instanceof List) {
                            for (Object o : (List<?>) data) {
                                if (o instanceof File) {
                                    acceptDrop((File) o);
                                    return true;
                                }
                            }
                        }
                    } catch (Exception ignored) {
                    }
                    return false;
                }
            });

            JButton importBtn = new FlatButton("Import", BLUE, WHITE, TEXT);
            importBtn.setPreferredSize(new Dimension(110, 30));
            importBtn.setMinimumSize(new Dimension(110, 30));
            importBtn.setMaximumSize(new Dimension(110, 30));
            importBtn.addActionListener(e -> chooseFile(filterDesc, exts));

            fileLabel = label("no file selected", MUTED, 12, false);
            fileLabel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));

            JPanel importRow = new JPanel(new BorderLayout());
            importRow.setBackground(BG);
            importRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

            JButton folderBtn = new FlatButton("Open folder", GRAY_BTN, LINE, TEXT);
            folderBtn.setPreferredSize(new Dimension(120, 30));
            folderBtn.setMinimumSize(new Dimension(120, 30));
            folderBtn.setMaximumSize(new Dimension(120, 30));
            folderBtn.addActionListener(e -> openFolderOf());

            JPanel buttonsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            buttonsRow.setOpaque(false);
            buttonsRow.add(importBtn);
            buttonsRow.add(folderBtn);

            importRow.add(buttonsRow, BorderLayout.WEST);
            importRow.add(fileLabel, BorderLayout.CENTER);

            JPanel sep = new JPanel();
            sep.setBackground(LINE);
            sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
            sep.setPreferredSize(new Dimension(0, 1));

            JLabel outTitle = label("Output settings", TITLE, 12, true);
            outTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
            outTitle.setBorder(BorderFactory.createEmptyBorder(14, 0, 8, 0));

            formatDd = new Dropdown(formats, formats[0]);
            codecDd = codecs == null ? null : new Dropdown(codecs, codecs[0]);
            qualityDd = qualities == null ? null : new Dropdown(qualities, qualities[0]);
            bitrateDd = bitrates == null ? null : new Dropdown(bitrates, bitrates[0]);
            bgDd = backgrounds == null ? null : new Dropdown(backgrounds, backgrounds[0]);

            codecInfo = label("-", MUTED, 12, false);

            if ("Video".equals(kind) && codecDd != null) {
                formatDd.addChangeListener(this::syncVideoCodecs);
                syncVideoCodecs();
            } else {
                formatDd.addChangeListener(this::syncCodecInfo);
                syncCodecInfo();
            }

            status = label(" ", MUTED, 11, false);

            JButton convertBtn = new FlatButton("Convert", GREEN, WHITE, Color.BLACK);
            convertBtn.setPreferredSize(new Dimension(180, 34));
            convertBtn.setMinimumSize(new Dimension(180, 34));
            convertBtn.setMaximumSize(new Dimension(180, 34));
            convertBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
            convertBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

            final JButton cancelBtn = new FlatButton("Cancel", RED_BTN, LINE, TEXT);
            cancelBtn.setPreferredSize(new Dimension(110, 34));
            cancelBtn.setMinimumSize(new Dimension(110, 34));
            cancelBtn.setMaximumSize(new Dimension(110, 34));
            cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
            cancelBtn.setEnabled(false);
            cancelBtn.addActionListener(e -> cancelConvert(cancelBtn));

            convertBtn.addActionListener(e -> startConvert(convertBtn, cancelBtn));

            status.setAlignmentX(Component.CENTER_ALIGNMENT);
            status.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

            add(importRow);
            add(Box.createVerticalStrut(14));
            add(sep);
            add(outTitle);
            add(settingRow("Format", formatDd));
            if (codecDd != null) {
                add(Box.createVerticalStrut(8));
                add(settingRow("Codec", codecDd));
            } else if ("Audio".equals(kind) || "Extract".equals(kind)) {
                add(Box.createVerticalStrut(8));
                add(settingRow("Codec", codecInfo));
            }
            if (qualityDd != null) {
                add(Box.createVerticalStrut(8));
                add(settingRow("Quality", qualityDd));
            }
            if (bitrateDd != null) {
                add(Box.createVerticalStrut(8));
                add(settingRow("Bitrate", bitrateDd));
            }
            if (bgDd != null) {
                add(Box.createVerticalStrut(8));
                add(settingRow("Background", bgDd));
            }
            add(Box.createVerticalGlue());

            // внизу: Конвертировать + Открыть папку рядом
            JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
            bottomRow.setOpaque(false);
            bottomRow.setAlignmentX(Component.CENTER_ALIGNMENT);
            bottomRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

            JButton folderBottom = new FlatButton("Open folder", GRAY_BTN, LINE, TEXT);
            folderBottom.setPreferredSize(new Dimension(120, 34));
            folderBottom.setMinimumSize(new Dimension(120, 34));
            folderBottom.setMaximumSize(new Dimension(120, 34));
            folderBottom.addActionListener(e -> openFolderOf());

            bottomRow.add(convertBtn);
            bottomRow.add(cancelBtn);
            bottomRow.add(folderBottom);

            add(bottomRow);
            add(status);
        }

        private void chooseFile(String desc, String[] exts) {
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Import");
            fc.setAcceptAllFileFilterUsed(true);
            fc.addChoosableFileFilter(new FileNameExtensionFilter(desc, exts));
            if (fc.showOpenDialog(ZimConvert.this) != JFileChooser.APPROVE_OPTION) return;

            file = fc.getSelectedFile();
            fileLabel.setText(file.getName());
            fileLabel.setForeground(TEXT);
            status.setText(" ");
        }

        private void acceptDrop(File f) {
            if (f == null || !f.isFile()) return;

            String n = f.getName().toLowerCase(Locale.ROOT);
            boolean ok = false;
            for (String e : exts) {
                if (n.endsWith("." + e)) {
                    ok = true;
                    break;
                }
            }
            if (!ok) {
                status.setForeground(ORANGE);
                status.setText("Этот тип файла не для этой вкладки");
                return;
            }

            file = f;
            fileLabel.setText(f.getName());
            fileLabel.setForeground(TEXT);
            status.setForeground(MUTED);
            status.setText(" ");
        }

        private void openFolderOf() {
            File target = null;
            if (lastOutput != null && lastOutput.getParentFile() != null) {
                target = lastOutput.getParentFile();
            } else if (file != null && file.getParentFile() != null) {
                target = file.getParentFile();
            }
            if (target == null) {
                target = new File(System.getProperty("user.home"));
            }
            try {
                Desktop.getDesktop().open(target);
            } catch (Exception ignored) {
            }
        }

        private void syncVideoCodecs() {
            if (codecDd == null) return;
            String f = formatDd.getValue();
            if ("WEBM".equals(f)) {
                codecDd.setOptions(new String[]{"VP9  (webm)"}, "VP9  (webm)");
            } else if ("AVI".equals(f)) {
                codecDd.setOptions(new String[]{"H.264  (avi)"}, "H.264  (avi)");
            } else {
                codecDd.setOptions(new String[]{
                        "H.264  (mp4/mkv/mov)", "H.265  (mp4/mkv/mov)"}, "H.264  (mp4/mkv/mov)");
            }
        }

        private void syncCodecInfo() {
            codecInfo.setText(encoderFor(formatDd.getValue()));
        }

        private String encoderFor(String format) {
            if ("M4A".equals(format)) return "AAC  →  .m4a";
            if ("WAV".equals(format)) return "PCM 16-bit  →  .wav";
            if ("OGG".equals(format)) return "Vorbis  →  .ogg";
            if ("FLAC".equals(format)) return "FLAC  →  .flac";
            return "MP3 (lame)  →  .mp3";
        }

        private void startConvert(JButton btn, JButton cancelBtn) {
            if (file == null) {
                status.setForeground(ORANGE);
                status.setText("Сначала выбери файл");
                return;
            }

            String dir = resolveFfmpegDir();
            if (dir == null) {
                status.setForeground(ORANGE);
                status.setText("ffmpeg не найден");
                return;
            }

            final File out = outputFile(file);
            final List<String> cmd = buildArgs(dir, file, out);
            // проценты рендера: ffmpeg пишет прогресс в stdout, длительность берём у ffprobe
            cmd.add(1, "pipe:1");
            cmd.add(1, "-progress");
            cmd.add(1, "-nostats");

            cancelled = false;
            btn.setEnabled(false);
            cancelBtn.setEnabled(true);
            status.setForeground(MUTED);
            status.setText("Конвертация…");

            new Thread(() -> {
                final double duration = "Photo".equals(kind) ? 0 : probeDuration(dir, file);
                final String err = runFfmpeg(cmd, duration, pct -> {
                    if (cancelled) return;
                    status.setForeground(MUTED);
                    status.setText("Конвертация… " + pct + "%");
                });
                final boolean wasCancelled = cancelled;
                SwingUtilities.invokeLater(() -> {
                    btn.setEnabled(true);
                    cancelBtn.setEnabled(false);
                    if (wasCancelled && err != null) {
                        deleteQuietly(out);
                        status.setForeground(ORANGE);
                        status.setText("Отменено");
                        return;
                    }
                    if (err == null && out.isFile() && out.length() > 0) {
                        lastOutput = out;
                        status.setForeground(GREEN);
                        status.setText("Готово: " + out.getName());
                    } else {
                        status.setForeground(ORANGE);
                        status.setText("Ошибка конвертации");
                        showLog(err == null ? "файл не создан" : err);
                    }
                });
            }).start();
        }

        private void cancelConvert(JButton cancelBtn) {
            cancelled = true;
            cancelBtn.setEnabled(false);
            status.setForeground(ORANGE);
            status.setText("Отмена…");
            Process p = activeProcess;
            if (p != null) {
                try {
                    p.destroyForcibly();
                } catch (Exception ignored) {
                }
            }
        }

        private void deleteQuietly(File f) {
            try {
                if (f != null && f.isFile()) {
                    Files.deleteIfExists(f.toPath());
                }
            } catch (Exception ignored) {
            }
        }

        private void showLog(String log) {
            File saved = writeLog("ffmpeg-" + stamp() + ".log", log);

            JTextArea area = new JTextArea(log);
            area.setEditable(false);
            area.setFont(new Font("Consolas", Font.PLAIN, 11));
            JScrollPane sp = new JScrollPane(area);
            sp.setPreferredSize(new Dimension(620, 300));

            String msg = saved == null
                    ? "ffmpeg вернул ошибку"
                    : "ffmpeg вернул ошибку. Лог: " + saved.getAbsolutePath();

            Object[] options = {"Открыть папку с логами", "OK"};
            int r = JOptionPane.showOptionDialog(ZimConvert.this, sp, msg,
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, options, options[1]);
            if (r == 0) openLogs();
        }

        private File outputFile(File src) {
            String ext = formatDd.getValue().toLowerCase(Locale.ROOT);

            String base = src.getName();
            int dot = base.lastIndexOf('.');
            if (dot > 0) base = base.substring(0, dot);

            File dir = src.getParentFile() == null ? new File(".") : src.getParentFile();
            File out = new File(dir, base + "_conv." + ext);
            int n = 1;
            while (out.exists()) {
                out = new File(dir, base + "_conv" + n + "." + ext);
                n++;
            }
            return out;
        }

        private List<String> buildArgs(String dir, File src, File out) {
            if ("AudioVideo".equals(kind)) return buildAudioVideoArgs(dir, src, out);
            List<String> cmd = new ArrayList<>();
            cmd.add(exe(dir, "ffmpeg"));
            cmd.add("-y");
            cmd.add("-i");
            cmd.add(src.getAbsolutePath());

            String format = formatDd.getValue();
            String quality = qualityDd == null ? "High" : qualityDd.getValue();
            String codec = codecDd == null ? null : codecDd.getValue();
            String bitrate = bitrateDd == null ? null : bitrateDd.getValue();

            if ("Video".equals(kind)) {
                String vcodec;
                String acodec = "aac";

                if ("WEBM".equals(format)) {
                    vcodec = "libvpx-vp9";
                    acodec = "libopus";
                } else if (codec != null && codec.startsWith("H.265")) {
                    vcodec = "libx265";
                } else {
                    vcodec = "libx264";
                }

                cmd.add("-c:v");
                cmd.add(vcodec);
                cmd.add("-preset");
                cmd.add("veryfast");

                if (bitrate != null && !"Auto".equals(bitrate)) {
                    cmd.add("-b:v");
                    cmd.add(bitrate.replace(" Mbps", "M"));
                } else {
                    cmd.add("-crf");
                    cmd.add(String.valueOf(crfFor(quality)));
                }

                cmd.add("-pix_fmt");
                cmd.add("yuv420p");

                cmd.add("-c:a");
                cmd.add(acodec);
                cmd.add("-b:a");
                cmd.add("192k");
            } else if ("Audio".equals(kind) || "Extract".equals(kind)) {
                cmd.add("-vn");

                String acodec;
                if ("M4A".equals(format)) {
                    acodec = "aac";
                } else if ("WAV".equals(format)) {
                    acodec = "pcm_s16le";
                } else if ("OGG".equals(format)) {
                    acodec = "libvorbis";
                } else if ("FLAC".equals(format)) {
                    acodec = "flac";
                } else {
                    acodec = "libmp3lame";
                }

                cmd.add("-c:a");
                cmd.add(acodec);

                if (bitrate != null && !"FLAC".equals(format)) {
                    cmd.add("-b:a");
                    cmd.add(bitrate.replace(" kbps", "k"));
                }
                if ("WAV".equals(format)) {
                    cmd.add("-ar");
                    cmd.add("44100");
                    cmd.add("-ac");
                    cmd.add("2");
                }
            } else {
                if ("JPG".equals(format)) {
                    cmd.add("-q:v");
                    cmd.add(String.valueOf(jpgQ(quality)));
                }
                cmd.add("-frames:v");
                cmd.add("1");
            }

            cmd.add(out.getAbsolutePath());
            return cmd;
        }

        // аудио → видео: чёрный пустой кадр или серый фон с крупной нотой
        private List<String> buildAudioVideoArgs(String dir, File src, File out) {
            List<String> cmd = new ArrayList<>();
            cmd.add(exe(dir, "ffmpeg"));
            cmd.add("-y");

            int w = 1920, h = 1080;
            String bg = bgDd == null ? "Black (empty)" : bgDd.getValue();
            File png = null;
            if (bg.startsWith("Gray")) {
                png = musicBackgroundPng(w, h);
            }
            if (png != null) {
                cmd.add("-loop");
                cmd.add("1");
                cmd.add("-i");
                cmd.add(png.getAbsolutePath());
            } else {
                cmd.add("-f");
                cmd.add("lavfi");
                cmd.add("-i");
                cmd.add("color=c=black:s=" + w + "x" + h + ":r=30");
            }
            cmd.add("-i");
            cmd.add(src.getAbsolutePath());

            cmd.add("-map");
            cmd.add("0:v");
            cmd.add("-map");
            cmd.add("1:a");

            cmd.add("-c:v");
            cmd.add("libx264");
            cmd.add("-preset");
            cmd.add("veryfast");
            cmd.add("-crf");
            cmd.add(String.valueOf(crfFor(qualityDd == null ? "High" : qualityDd.getValue())));
            cmd.add("-pix_fmt");
            cmd.add("yuv420p");
            cmd.add("-r");
            cmd.add("30");

            cmd.add("-c:a");
            cmd.add("aac");
            cmd.add("-b:a");
            cmd.add(bitrateDd == null ? "192k"
                    : bitrateDd.getValue().replace(" kbps", "k"));

            cmd.add("-shortest");
            cmd.add(out.getAbsolutePath());
            return cmd;
        }

        private int crfFor(String quality) {
            if ("Medium".equals(quality)) return 23;
            if ("Low".equals(quality)) return 28;
            return 18;
        }

        private int jpgQ(String quality) {
            if ("Medium".equals(quality)) return 5;
            if ("Low".equals(quality)) return 10;
            return 2;
        }
    }

    // фон для аудио → видео: нейтральный серый с крупной нотой по центру
    private static File musicBackgroundPng(int w, int h) {
        try {
            File dir = new File(logsDir().getParentFile(), "bg");
            dir.mkdirs();
            File f = new File(dir, "music_" + w + "x" + h + ".png");
            if (f.isFile() && f.length() > 1000) return f;

            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setColor(new Color(0x3A, 0x3D, 0x44));
            g.fillRect(0, 0, w, h);

            int size = (int) (h * 0.62);
            String note = "♪";
            Font font = new Font("Segoe UI Symbol", Font.PLAIN, size);
            if (!font.canDisplay('♪')) font = new Font("Segoe UI", Font.PLAIN, size);
            if (!font.canDisplay('♪')) font = new Font("Dialog", Font.PLAIN, size);
            g.setFont(font);

            FontMetrics fm = g.getFontMetrics();
            int tw = fm.stringWidth(note);
            int asc = fm.getAscent();
            int desc = fm.getDescent();
            g.setColor(new Color(0x8E, 0x93, 0x9C));
            g.drawString(note, (w - tw) / 2, (h + asc - desc) / 2);
            g.dispose();

            ImageIO.write(img, "png", f);
            return f;
        } catch (Exception e) {
            return null;
        }
    }

    private JPanel settingRow(String name, JComponent field) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setBackground(BG);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel l = label(name, MUTED, 12, false);
        l.setPreferredSize(new Dimension(80, 20));

        row.add(l, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private static File logsDir() {
        String base = System.getenv("LOCALAPPDATA");
        if (base == null || base.isEmpty()) {
            base = System.getProperty("user.home");
        }
        File dir = new File(base, "ZimConvert" + File.separator + "logs");
        dir.mkdirs();
        return dir;
    }

    private static File writeLog(String name, String text) {
        try {
            File f = new File(logsDir(), name);
            Files.writeString(f.toPath(), text, StandardCharsets.UTF_8);
            return f;
        } catch (Exception e) {
            return null;
        }
    }

    private static String stamp() {
        return new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
    }

    private static void openLogs() {
        try {
            Desktop.getDesktop().open(logsDir());
        } catch (Exception ignored) {
        }
    }

    private static void reportCrash(Throwable e) {
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));

        File saved = writeLog("error-" + stamp() + ".log", sw.toString());
        String where = saved == null ? "(не удалось записать лог)" : saved.getAbsolutePath();

        SwingUtilities.invokeLater(() -> {
            String msg = "Что-то сломалось:\n"
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage())
                    + "\n\nЛог сохранён:\n" + where;
            Object[] options = {"Открыть папку с логами", "OK"};
            int r = JOptionPane.showOptionDialog(null, msg, "ZimConvert",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.ERROR_MESSAGE,
                    null, options, options[1]);
            if (r == 0) openLogs();
        });
    }

    private String ffmpegDir = null;
    private volatile Process activeProcess;

    private String resolveFfmpegDir() {
        if (ffmpegDir != null) return ffmpegDir;

        String[] rel = {"ffmpeg\\bin", "ffmpeg", "bin", ""};

        String appPath = System.getProperty("jpackage.app-path");
        if (appPath != null) {
            File exeDir = new File(appPath).getParentFile();
            if (exeDir != null) {
                for (String r : rel) {
                    File d = r.isEmpty() ? exeDir : new File(exeDir, r);
                    if (hasFfmpeg(d.getAbsolutePath())) {
                        ffmpegDir = d.getAbsolutePath();
                        return ffmpegDir;
                    }
                }
                File appDir = new File(exeDir, "app");
                for (String r : rel) {
                    File d = r.isEmpty() ? appDir : new File(appDir, r);
                    if (hasFfmpeg(d.getAbsolutePath())) {
                        ffmpegDir = d.getAbsolutePath();
                        return ffmpegDir;
                    }
                }
            }
        }

        try {
            File jar = new File(ZimConvert.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            File base = jar.isFile() ? jar.getParentFile() : jar;
            for (String r : rel) {
                File d = r.isEmpty() ? base : new File(base, r);
                if (hasFfmpeg(d.getAbsolutePath())) {
                    ffmpegDir = d.getAbsolutePath();
                    return ffmpegDir;
                }
            }
        } catch (Exception ignored) {
        }

        String[] candidates = {
                "C:\\ffmpeg\\bin",
                "C:\\Program Files\\ffmpeg\\bin",
                "C:\\Program Files (x86)\\ffmpeg\\bin",
                "C:\\Users\\NAVI\\ffmpeg\\bin",
                "C:\\Users\\NAVI\\Downloads\\ffmpeg\\bin"
        };

        for (String cand : candidates) {
            if (hasFfmpeg(cand)) {
                ffmpegDir = cand;
                return cand;
            }
        }

        if (commandWorks("ffprobe")) {
            ffmpegDir = "";
            return "";
        }

        return null;
    }

    private boolean hasFfmpeg(String dir) {
        if (dir == null || dir.isEmpty()) return false;
        return new File(dir, "ffmpeg.exe").isFile() && new File(dir, "ffprobe.exe").isFile();
    }

    private boolean commandWorks(String cmd) {
        try {
            ProcessBuilder pb = new ProcessBuilder(cmd, "-version");
            pb.redirectErrorStream(true);
            Process p = pb.start();
            p.getInputStream().readAllBytes();
            return p.waitFor() == 0;
        } catch (Exception e) {
            return false;
        }
    }

    private String exe(String dir, String name) {
        if (dir == null || dir.isEmpty()) return name;
        return new File(dir, name + ".exe").getAbsolutePath();
    }

    private String runFfmpeg(List<String> cmd, double durationSec,
                             java.util.function.IntConsumer onPercent) {
        try {
            ProcessBuilder pb = new ProcessBuilder(cmd);
            Process p = pb.start();
            activeProcess = p;

            // stderr — лог ffmpeg, читаем отдельным потоком
            StringBuilder log = new StringBuilder();
            Thread errReader = new Thread(() -> {
                try (BufferedReader r = new BufferedReader(
                        new InputStreamReader(p.getErrorStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = r.readLine()) != null) {
                        synchronized (log) {
                            log.append(line).append('\n');
                            if (log.length() > 6000) {
                                log.delete(0, log.length() - 6000);
                            }
                        }
                    }
                } catch (Exception ignored) {
                }
            });
            errReader.setDaemon(true);
            errReader.start();

            // stdout — прогресс (-progress pipe:1)
            int lastPct = -1;
            try (BufferedReader r = new BufferedReader(
                    new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = r.readLine()) != null) {
                    if (durationSec <= 0 || onPercent == null) continue;
                    double sec = parseProgressSeconds(line);
                    if (sec < 0) continue;
                    int pct = (int) Math.round(sec / durationSec * 100.0);
                    if (pct < 0) pct = 0;
                    if (pct > 99) pct = 99;
                    if (pct != lastPct) {
                        lastPct = pct;
                        final int shown = pct;
                        SwingUtilities.invokeLater(() -> onPercent.accept(shown));
                    }
                }
            }

            int code = p.waitFor();
            errReader.join(2000);

            String tail;
            synchronized (log) {
                tail = log.toString();
            }
            if (code != 0) {
                return "код " + code + "\n" + tail;
            }
            return null;
        } catch (Exception e) {
            return e.getMessage() == null ? e.toString() : e.getMessage();
        } finally {
            activeProcess = null;
        }
    }

    // out_time=00:00:03.203333, в свежих сборках ещё out_time_us=3203333
    private double parseProgressSeconds(String line) {
        try {
            if (line.startsWith("out_time=")) {
                String v = line.substring("out_time=".length()).trim();
                if (v.startsWith("N/A")) return -1;
                String[] parts = v.split(":");
                if (parts.length != 3) return -1;
                double h = Double.parseDouble(parts[0]);
                double m = Double.parseDouble(parts[1]);
                double s = Double.parseDouble(parts[2]);
                return h * 3600 + m * 60 + s;
            }
            if (line.startsWith("out_time_us=")) {
                String v = line.substring("out_time_us=".length()).trim();
                if (v.startsWith("N/A")) return -1;
                return Long.parseLong(v) / 1_000_000.0;
            }
        } catch (NumberFormatException ignored) {
        }
        return -1;
    }

    private double probeDuration(String dir, File src) {
        try {
            List<String> cmd = new ArrayList<>();
            cmd.add(exe(dir, "ffprobe"));
            cmd.add("-v");
            cmd.add("error");
            cmd.add("-show_entries");
            cmd.add("format=duration");
            cmd.add("-of");
            cmd.add("default=noprint_wrappers=1:nokey=1");
            cmd.add(src.getAbsolutePath());

            ProcessBuilder pb = new ProcessBuilder(cmd);
            Process p = pb.start();
            String out = new String(p.getInputStream().readAllBytes(),
                    StandardCharsets.UTF_8).trim();
            p.waitFor();
            if (out.isEmpty()) return 0;
            double d = Double.parseDouble(out.split("\\s+")[0]);
            return d > 0 ? d : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    private JDialog guideDialog;
    private JPanel clickBlockPane;
    private boolean guideOpen = false;

    private void setGuideBlocking(boolean block) {
        guideOpen = block;
        clickBlockPane.setVisible(block);
    }

    private void showGuide() {
        if (guideDialog != null && guideDialog.isVisible()) {
            guideDialog.toFront();
            return;
        }

        guideDialog = new JDialog(this, "Guide", false);
        guideDialog.setResizable(false);
        guideDialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                setGuideBlocking(false);
            }
        });

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE, 2),
                BorderFactory.createEmptyBorder(14, 16, 12, 16)));

        JLabel title = label("Как пользоваться", TITLE, 14, true);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JTextPane text = new JTextPane();
        text.setContentType("text/html");
        text.setText(guideHtml());
        text.setEditable(false);
        text.setBackground(PANEL);
        text.setForeground(TEXT);
        text.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JScrollPane sp = new JScrollPane(text);
        sp.setPreferredSize(new Dimension(520, 380));
        sp.setBorder(BorderFactory.createLineBorder(LINE, 1));
        sp.getVerticalScrollBar().setUnitIncrement(16);

        JButton close = new FlatButton("OK", GREEN, WHITE, Color.BLACK);
        close.setPreferredSize(new Dimension(90, 28));
        close.addActionListener(e -> guideDialog.dispose());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.setBackground(BG);
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        bottom.add(close);

        p.add(title, BorderLayout.NORTH);
        p.add(sp, BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);

        guideDialog.setContentPane(p);
        guideDialog.pack();
        guideDialog.setLocationRelativeTo(this);
        setGuideBlocking(true);
        guideDialog.setVisible(true);
    }

    private String guideHtml() {
        return "<html><body style='font-family:Segoe UI; color:#EDEFF2;'>"
                + "<p><b><font color='#C9A3E8'>Импорт</font></b><br>"
                + "Кнопка Import или перетащи файл прямо в окно — он попадёт в открытую вкладку. "
                + "Файл чужого типа (например, видео в Photo) вкладка не примет и скажет об этом."
                + "</p>"

                + "<p><b><font color='#C9A3E8'>Video</font></b><br>"
                + "MP4 / MKV / MOV — H.264 или H.265. WEBM — только VP9 (+ Opus). AVI — только H.264.<br>"
                + "В списке кодеков рядом подписан контейнер: H.264 (mp4/mkv/mov), VP9 (webm) и так далее.<br>"
                + "Bitrate = Auto → качество задаётся через CRF. Выбрал битрейт → он главный, Quality не действует."
                + "</p>"

                + "<p><b><font color='#C9A3E8'>Audio</font></b><br>"
                + "Только аудиофайлы. Кодек выбирать не нужно — он следует из формата:<br>"
                + "MP3 → MP3 (lame) .mp3 · M4A → AAC .m4a · OGG → Vorbis .ogg · "
                + "WAV → PCM 16-bit .wav · FLAC → FLAC .flac."
                + "</p>"

                + "<p><b><font color='#C9A3E8'>Video → Audio</font></b><br>"
                + "Достаёт звук из видео. В файле обязательно должна быть звуковая дорожка — "
                + "если её нет, будет ошибка."
                + "</p>"

                + "<p><b><font color='#C9A3E8'>Photo</font></b><br>"
                + "PNG / JPG / WEBP / BMP. Анимированные webp и gif → сохраняется только первый кадр. "
                + "Прозрачность остаётся в PNG и WEBP, в JPG и BMP её нет."
                + "</p>"

                + "<p><b><font color='#C9A3E8'>Audio → Video</font></b><br>"
                + "Делает видео из аудио. Background:<br>"
                + "• <b>Black (empty)</b> — чёрный кадр без картинки;<br>"
                + "• <b>Gray + note</b> — нейтральный серый фон с крупной нотой по центру (на большую часть экрана).<br>"
                + "Разрешение 1920×1080, 30 fps. Длина видео = длина звука. "
                + "Звук перекодируется в AAC с выбранным битрейтом."
                + "</p>"

                + "<p><b><font color='#C9A3E8'>Куда сохраняется</font></b><br>"
                + "Рядом с исходным файлом, к имени добавляется _conv. "
                + "Существующие файлы не перезаписываются: _conv1, _conv2 и так далее."
                + "</p>"

                + "<p><b><font color='#C9A3E8'>Open folder</font></b><br>"
                + "Есть в двух местах: сверху рядом с Import и внизу рядом с Convert. "
                + "Открывает папку с результатом, а если конвертации ещё не было — папку выбранного файла."
                + "</p>"

                + "<p><b><font color='#C9A3E8'>Cancel (отмена)</font></b><br>"
                + "Кнопка серая и неактивная, пока ничего не происходит. Во время конвертации она загорается: "
                + "жмёшь — рендер сразу прерывается, недоделанный файл удаляется, в статусе появляется «Отменено»."
                + "</p>"

                + "<p><b><font color='#C9A3E8'>Если что-то пошло не так</font></b><br>"
                + "Появится окно с логом ffmpeg. Кнопка «Открыть папку с логами» покажет папку "
                + "%LOCALAPPDATA%\\ZimConvert\\logs со всеми логами."
                + "</p>"

                + "<p><b><font color='#C9A3E8'>Лицензия</font></b><br>"
                + "ZimConvert © 2026 ZimSoft · MIT License · @Zimberkik.<br>"
                + "Программа открытая: код можно читать, менять и распространять, главное — сохранить "
                + "копирайт и текст лицензии MIT. Поставляется «как есть», без гарантий."
                + "</p>"

                + "<p><b><font color='#C9A3E8'>Исходники</font></b><br>"
                + "github.com/Zimberkik/ZimConvert — там же релизы, установщики и архив с исходниками."
                + "</p>"

                + "</body></html>";
    }

    static class InfoButton extends JButton {
        InfoButton() {
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setFocusable(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setToolTipText("Guide");
            Dimension d = new Dimension(22, 22);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(getModel().isRollover() ? HOVER : PANEL);
            g2.fillOval(0, 0, 21, 21);
            g2.setColor(LINE);
            g2.drawOval(0, 0, 20, 20);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(TEXT);
            g2.drawString("i", (22 - fm.stringWidth("i")) / 2, 15);

            g2.dispose();
        }
    }

    static class TabButton extends JButton {
        private final String caption;
        private boolean active;

        TabButton(String caption) {
            super(caption);
            this.caption = caption;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setFocusable(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            int tw = Math.max(112, getFontMetrics(getFont()).stringWidth(caption) + 40);
            Dimension d = new Dimension(tw, 34);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
        }

        void setActive(boolean a) {
            active = a;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (active) {
                g2.setColor(PANEL);
                g2.fillRect(0, 0, getWidth(), getHeight());
            } else if (getModel().isRollover()) {
                g2.setColor(HOVER);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }

            g2.setColor(LINE);
            g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);

            if (active) {
                g2.setColor(GREEN);
                g2.fillRect(0, getHeight() - 3, getWidth(), 3);
            }

            g2.setFont(getFont());
            g2.setColor(active ? TEXT : MUTED);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(caption,
                    (getWidth() - fm.stringWidth(caption)) / 2,
                    (getHeight() - fm.getHeight()) / 2 + fm.getAscent());

            g2.dispose();
        }
    }

    static class FlatButton extends JButton {
        private final Color fill;
        private final Color border;

        FlatButton(String text, Color fill, Color border, Color textColor) {
            super(text);
            this.fill = fill;
            this.border = border;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setFocusable(false);
            setForeground(textColor);
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            boolean on = isEnabled();
            Color c = fill;
            if (!on) {
                c = mix(fill, BG, 0.55);
            } else if (getModel().isRollover()) {
                c = new Color(
                        Math.min(255, fill.getRed() + 18),
                        Math.min(255, fill.getGreen() + 18),
                        Math.min(255, fill.getBlue() + 18));
            } else if (getModel().isPressed()) {
                c = new Color(
                        Math.max(0, fill.getRed() - 15),
                        Math.max(0, fill.getGreen() - 15),
                        Math.max(0, fill.getBlue() - 15));
            }
            g2.setColor(c);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(on ? border : mix(border, BG, 0.55));
            g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
            g2.dispose();
            super.paintComponent(g);
        }

        private static Color mix(Color a, Color b, double t) {
            return new Color(
                    (int) Math.round(a.getRed() * (1 - t) + b.getRed() * t),
                    (int) Math.round(a.getGreen() * (1 - t) + b.getGreen() * t),
                    (int) Math.round(a.getBlue() * (1 - t) + b.getBlue() * t));
        }
    }

    static class Dropdown extends JButton {
        private String[] options;
        private String value;
        private JDialog popup;
        private final List<Runnable> changeListeners = new ArrayList<>();

        Dropdown(String[] options, String initial) {
            this.options = options;
            this.value = initial;
            setText("  " + value);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            setForeground(TEXT);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFocusable(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(200, 28));
            setMaximumSize(new Dimension(200, 28));
            addActionListener(e -> openMenu());
        }

        String getValue() {
            return value;
        }

        void setOptions(String[] opts, String initial) {
            options = opts;
            value = initial;
            setText("  " + value);
            repaint();
        }

        void addChangeListener(Runnable r) {
            changeListeners.add(r);
        }

        private void fireChange() {
            for (Runnable r : changeListeners) {
                r.run();
            }
        }

        private void openMenu() {
            if (popup != null && popup.isVisible()) {
                popup.dispose();
                return;
            }

            Window owner = SwingUtilities.getWindowAncestor(this);
            popup = new JDialog(owner, Dialog.ModalityType.MODELESS);
            popup.setUndecorated(true);

            JPanel p = new JPanel();
            p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
            p.setBackground(PANEL);
            p.setBorder(BorderFactory.createLineBorder(LINE, 1));

            for (String option : options) {
                JLabel item = new JLabel("  " + option);
                item.setOpaque(true);
                item.setBackground(PANEL);
                item.setForeground(TEXT);
                item.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                item.setPreferredSize(new Dimension(200, 26));
                item.setMaximumSize(new Dimension(200, 26));
                item.setCursor(new Cursor(Cursor.HAND_CURSOR));

                item.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        item.setBackground(HOVER);
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        item.setBackground(PANEL);
                    }

                    @Override
                    public void mousePressed(MouseEvent e) {
                        value = option;
                        setText("  " + value);
                        fireChange();
                        popup.dispose();
                    }
                });

                p.add(item);
            }

            popup.setContentPane(p);
            popup.pack();

            Point loc = getLocationOnScreen();
            popup.setLocation(loc.x, loc.y + getHeight());

            popup.addWindowFocusListener(new WindowAdapter() {
                @Override
                public void windowLostFocus(WindowEvent e) {
                    popup.dispose();
                }
            });

            popup.setVisible(true);
            popup.requestFocus();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(getModel().isRollover() ? HOVER : PANEL);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(LINE);
            g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
            g2.dispose();

            super.paintComponent(g);

            Graphics2D g3 = (Graphics2D) g.create();
            g3.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int ax = getWidth() - 16;
            int ay = getHeight() / 2;
            g3.setColor(TEXT);
            g3.fillPolygon(
                    new int[]{ax - 4, ax + 4, ax},
                    new int[]{ay - 2, ay - 2, ay + 3}, 3);
            g3.dispose();
        }
    }
}
