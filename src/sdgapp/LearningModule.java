// Name: Caleb
// Matrix Number: 102483
// Contribution: Created the LearningModule class to manage educational content.
// Tester : Fahdil

package sdgapp;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import javax.sound.sampled.*;

/*LearningModule serves as the primary educational interface of the application.
  It implements a slide-based content viewer with media integration (audio/video).
 */
public class LearningModule extends JPanel implements Navigable {
    // Directories for image and audio assets
    private static final String IMAGE_DIR = "assets" + File.separator + "Pics";
    private static final String AUDIO_DIR = "assets" + File.separator + "audio";
    
    // State management for navigation
    private int currentSlide = 0;
    private final int TOTAL_SLIDES = 10;

    // UI components for displaying content
    private JLabel titleLabel;
    private JTextPane contentTextPane;
    private JLabel audioStatusLabel;
    private JLabel videoStatusLabel;
    
    private JPanel dynamicImagePanel;
    private JLabel illustrationImageLabel;
    private JLabel illustrationCaption;

    // Audio player component
    private Clip currentAudioClip;

    // UI color palette (Tron-themed)
    private final Color TRON_BLACK      = new Color(6, 9, 15);
    private final Color TRON_GRID_BLUE  = new Color(13, 31, 49);
    private final Color TRON_CYAN       = new Color(0, 213, 255);
    private final Color TRON_ORANGE     = new Color(255, 115, 0);
    private final Color TRON_WHITE      = new Color(230, 248, 255);
    private final Color TRON_CORRUPT    = new Color(255, 0, 85);

    // Arrays storing textual and multimedia content per slide
    private final String[] titles = {
        "Welcome to SDGs", "What is SDG 4?", "Why Quality Education?",
        "Global Literacy", "Gender Equality", "Infrastructure Matters",
        "Empowering Teachers", "Lifelong Learning", "How You Can Help", "Take Action!"
    };

    private final String[] videoUrls = {
        "https://youtu.be/7dzFbP2AgFo?si=bpvHCSVK_SCH3QlH", // 1: Introduction to SDGs
        "https://youtu.be/LIExX9St4oA?si=jnWKRLVuAivvejgb", // 2: What is SDG 4?
        "https://youtu.be/HndV87XpkWg?si=3DxQHz4KqhQ6RS7k", // 3: Importance of Education
        "https://youtu.be/IqTf7j9JkcQ?si=53BwpLyTAN0lShqh", // 4: Global Literacy
        "https://youtu.be/2Oexo0jpstk?si=rDXEjkvuF-IAoitZ", // 5: Gender Equality
        "https://youtu.be/HnZ5njI3oI8?si=7z4v6Om_nKSKiawd", // 6: Infrastructure
        "https://youtu.be/Bbslggjhvxc?si=lvj6zN79qn3om0oq", // 7: Teachers
        "https://youtu.be/NljvcJUoNt4?si=l9GFhZ4-oB-Uuf49", // 8: Lifelong Learning
        "https://youtu.be/jPTnprTK3k8?si=6qplJIgf7l9ZrKdL", // 9: How to Help
        "https://youtu.be/Cz6CsdyRgsg?si=HbhgJ553LJnukGCp"  // 10: Take Action
    };

    private final String[] imageFilenames = {
        "welcome to sdg.png", "what is sdg 4.png", "why quality education.png",
        "global literacy.png", "gender equality.png", "infrastructure.png",
        "teachers.png", "lifelong learning.png", "how to help.png", "take action.png"
    };

    private final String[] imageCaptions = {
        "Transforming our world through unified development goals.",
        "Ensuring inclusive and equitable quality education for all.",
        "Education is the bedrock that breaks generations of systemic poverty.",
        "Targeting foundational language and arithmetic fluency worldwide.",
        "Eliminating gender disparities to establish equal learning tracks.",
        "Constructing safe, non-violent, inclusive, and effective facilities.",
        "Increasing the supply of qualified educators through international training.",
        "Expanding vocational training and affordable higher education.",
        "Support local literacy programs, schools, and educational initiatives.",
        "The grid requires your dedication. Advance knowledge, advance humanity."
    };

    private final Color[] imageBgColors = {
        new Color(10, 25, 40), new Color(15, 20, 35), new Color(8, 22, 38),
        new Color(12, 28, 45), new Color(14, 24, 42), new Color(9, 26, 40),
        new Color(11, 23, 39), new Color(13, 27, 44), new Color(7, 21, 36),
        new Color(16, 30, 50)
    };

    // HTML content bodies for each informational slide
    private final String[] htmlContents = {
        "<html><body style='background-color:#0D1F31; color:#E6F8FF; font-family:Monospaced; font-size:11px; margin:10px;'>"
        + "<h3 style='color:#00D5FF; border-bottom: 1px solid #00D5FF; padding-bottom:3px;'>THE 2030 GLOBAL MATRIX</h3>"
        + "The Sustainable Development Goals (SDGs) represent a universal call to action designed by the United Nations to end poverty, protect our planet, and ensure prosperity for all. These 17 integrated goals recognize that action in one area will affect outcomes in others, and that development must balance social, economic, and environmental sustainability. By 2030, the global community aims to foster a more equitable, inclusive, and stable future for every nation. This framework addresses the root causes of inequality and strives to leave no one behind. It requires collaboration between governments, the private sector, civil society, and individuals like you. Your engagement with this system is a vital component of the global effort to reach these ambitious targets. Together, we can transform the trajectory of our shared future."
        + "</body></html>",
        
        "<html><body style='background-color:#0D1F31; color:#E6F8FF; font-family:Monospaced; font-size:11px; margin:10px;'>"
        + "<h3 style='color:#FF7300; border-bottom: 1px solid #FF7300; padding-bottom:3px;'>CORE OBJECTIVE: SDG 4</h3>"
        + "SDG 4 is dedicated to ensuring inclusive and equitable quality education while promoting lifelong learning opportunities for everyone across the grid. Education is widely considered the most powerful tool for individual empowerment and societal advancement. It enables people to break free from the cycle of poverty and lead healthier, more sustainable lives. Achieving this goal requires us to remove barriers to schooling, such as poverty, conflict, and gender discrimination. We must also enhance the quality of educational experiences by integrating modern technology and updated curricula. By fostering critical thinking and essential skills, we prepare citizens to thrive in a rapidly changing world. Ultimately, SDG 4 acts as the foundation for achieving almost all other global development goals."
        + "</body></html>",

        "<html><body style='background-color:#0D1F31; color:#E6F8FF; font-family:Monospaced; font-size:11px; margin:10px;'>"
        + "<h3 style='color:#00D5FF; border-bottom: 1px solid #00D5FF; padding-bottom:3px;'>GRID REGENERATION</h3>"
        + "Quality education acts as a fundamental catalyst for breaking generational cycles of systemic poverty that trap communities worldwide. It equips individuals with the necessary knowledge, critical thinking, and technical skills to achieve upward socioeconomic mobility. Furthermore, an educated workforce is vital for driving innovation and sustainable economic growth in every sector of society. When individuals have access to learning, they are better able to make informed decisions about their health and environment. Education also fosters social cohesion, tolerance, and understanding, which are essential for peaceful coexistence. By investing in education, we are effectively investing in the infrastructure of a more resilient global society. This regeneration of knowledge is the key to unlocking potential across all connected networks."
        + "</body></html>",

        "<html><body style='background-color:#0D1F31; color:#E6F8FF; font-family:Monospaced; font-size:11px; margin:10px;'>"
        + "<h3 style='color:#FF7300; border-bottom: 1px solid #FF7300; padding-bottom:3px;'>LITERACY VECTOR</h3>"
        + "Despite significant global advancements, millions of children and adults still lack the foundational reading and mathematical computation skills required for daily life. Enhancing literacy and numeracy is paramount to ensuring that every individual can effectively participate in their local and global economy. Basic literacy is not merely a school-level metric; it is a human right that opens doors to employment and active citizenship. Without these basic tools, individuals are often marginalized and unable to access critical information or services. This focus on basic education provides the essential infrastructure needed for all further academic and professional learning journeys. We must prioritize resources to reach those in the most underserved regions of the grid. By boosting these statistics, we empower individuals to take control of their own narratives."
        + "</body></html>",

        "<html><body style='background-color:#0D1F31; color:#E6F8FF; font-family:Monospaced; font-size:11px; margin:10px;'>"
        + "<h3 style='color:#00D5FF; border-bottom: 1px solid #00D5FF; padding-bottom:3px;'>EQUIVALENT ACCESS LINK</h3>"
        + "Gender equality in education remains a cornerstone of SDG 4, requiring the persistent elimination of disparities that prevent girls and boys from attending school equally. Providing universal access ensures that all students, regardless of their gender, have the structural support necessary to learn and thrive. When girls are educated, they are more likely to participate in the workforce and contribute to the economic prosperity of their nations. Breaking down these gender-based barriers requires both policy changes and a shift in community attitudes toward education. An inclusive learning environment benefits everyone, as it introduces diverse perspectives and fosters a more collaborative spirit. We must continue to monitor and address these gaps to ensure true equality across the educational landscape. Fairness in access is the first step toward building a balanced and productive society."
        + "</body></html>",

        "<html><body style='background-color:#0D1F31; color:#E6F8FF; font-family:Monospaced; font-size:11px; margin:10px;'>"
        + "<h3 style='color:#FF7300; border-bottom: 1px solid #FF7300; padding-bottom:3px;'>PHYSICAL INFRASTRUCTURE</h3>"
        + "Effective learning environments require safe, non-violent, and inclusive facilities that are physically accessible to all students. Many regions still lack schools with reliable electricity, clean water, and adequate sanitation, which directly hinders the learning process. Upgrading these spaces with modern technology and safe structures significantly improves student outcomes and motivation. By investing in physical infrastructure, we create optimized conditions for effective teaching and learning to flourish. These improvements also include creating digital accessibility for remote areas, ensuring no one is excluded due to geography. A school should be a secure node where students feel empowered to explore ideas and develop skills. Commitment to this physical renewal is a practical step toward achieving educational excellence for all."
        + "</body></html>",

        "<html><body style='background-color:#0D1F31; color:#E6F8FF; font-family:Monospaced; font-size:11px; margin:10px;'>"
        + "<h3 style='color:#00D5FF; border-bottom: 1px solid #00D5FF; padding-bottom:3px;'>INSTRUCTOR EMPOWERMENT</h3>"
        + "Qualified teachers are the backbone of any successful educational system, yet many regions face a severe shortage of trained professionals. Empowering instructors through comprehensive training and ongoing professional development is essential for raising educational standards globally. Teachers need more than just resources; they need support systems, competitive incentives, and the freedom to innovate in their classrooms. Investing in our teachers directly accelerates technical deployment and enhances the quality of education delivered to every student. When instructors are respected and well-equipped, they create more engaging and effective learning pathways. We must also focus on recruiting diverse talent into the teaching profession to mirror the communities they serve. Supporting the educators is one of the most impactful ways to transform the educational landscape."
        + "</body></html>",

        "<html><body style='background-color:#0D1F31; color:#E6F8FF; font-family:Monospaced; font-size:11px; margin:10px;'>"
        + "<h3 style='color:#FF7300; border-bottom: 1px solid #FF7300; padding-bottom:3px;'>CONTINUOUS ROUTINES</h3>"
        + "Lifelong learning is not just a goal for individuals; it is a fundamental necessity in our rapidly changing and technologically advanced global landscape. Providing affordable vocational training and higher education allows individuals to constantly update their skills and adapt to new demands in the labor market. This approach ensures that workers remain resilient in the face of automation and shifting industrial needs. A culture of continuous education encourages curiosity and personal growth long after formal schooling ends. It enables communities to embrace change and participate fully in the digital economy. We should advocate for programs that make learning accessible to adults at every stage of their career journey. Commitment to this cycle of learning ensures that all sectors of society can remain competitive and innovative."
        + "</body></html>",

        "<html><body style='background-color:#0D1F31; color:#E6F8FF; font-family:Monospaced; font-size:11px; margin:10px;'>"
        + "<h3 style='color:#00D5FF; border-bottom: 1px solid #00D5FF; padding-bottom:3px;'>COMMUNITY INTERACTION</h3>"
        + "Community involvement is absolutely critical to the success of educational initiatives at the local level. By donating resources, supporting neighborhood schools, and mentoring students, individuals can make a tangible and lasting difference. Engaging with local schools strengthens the bridge between theoretical learning and real-world application. Every small act of support, whether it is volunteering time or sharing expertise, helps to strengthen the broader educational system. It fosters a culture of shared knowledge and collective responsibility for the success of the next generation. We should view education as a community-wide project that requires the participation of parents, businesses, and local leaders. Together, these interactions create a robust support network that benefits every student in the area."
        + "</body></html>",

        "<html><body style='background-color:#0D1F31; color:#E6F8FF; font-family:Monospaced; font-size:11px; margin:10px;'>"
        + "<h3 style='color:#FF0055; border-bottom: 1px solid #FF0055; padding-bottom:3px;'>SYSTEM MANIFESTO</h3>"
        + "Taking action for education starts with spreading awareness across your own social and digital networks. Advocate for local and national policies that prioritize sustained funding for quality schooling and equitable learning opportunities. Remember that by continuously learning yourself, you contribute to the collective advancement and intellectual growth of humanity. Participate in local advocacy groups to ensure education remains a primary item on the political agenda. You have the power to influence others and inspire them to value education as a core developmental pillar. Small, consistent actions can lead to massive systemic changes over time. Your dedication to this cause is the final piece of the puzzle to secure a brighter future for the grid."
        + "</body></html>"
    };

    // Initializes the panel, layout, and first slide
    public LearningModule() {
        setLayout(new BorderLayout());
        setBackground(TRON_BLACK);
        add(buildCentralContainerLayout(), BorderLayout.CENTER);
        synchronizeSlideLayout();
    }

    // Loads a custom font or defaults to Century Gothic if loading fails
    private Font loadCustomFont(String fontPath, float size) {
        try {
            File fontFile = new File(fontPath);
            if (fontFile.exists()) {
                Font customFont = Font.createFont(Font.TRUETYPE_FONT, fontFile).deriveFont(Font.BOLD, size);
                GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
                ge.registerFont(customFont);
                return customFont;
            }
        } catch (FontFormatException | IOException e) {
            System.err.println("Error loading custom font: " + e.getMessage());
        }
        return new Font("Century Gothic", Font.BOLD, (int)size);
    }

    // Draws a Tron-style grid background
    private class TronGridPanel extends JPanel {
        public TronGridPanel(LayoutManager layout) { super(layout); setBackground(TRON_BLACK); }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(13, 31, 49, 90));
            for (int i = 0; i < getWidth(); i += 25) g2.drawLine(i, 0, i, getHeight());
            for (int j = 0; j < getHeight(); j += 25) g2.drawLine(0, j, getWidth(), j);
            g2.dispose();
        }
    }

    // Constructs the main UI dashboard layout
    private JPanel buildCentralContainerLayout() {
        JPanel coreContainerPanel = new TronGridPanel(new BorderLayout(0, 15));
        coreContainerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        titleLabel = new JLabel("DATA MODULE", SwingConstants.CENTER);
        titleLabel.setFont(loadCustomFont("assets/fonts/TRON.ttf", 14f));
        titleLabel.setForeground(TRON_CYAN);
        coreContainerPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel workspaceMatrixPanel = new JPanel(new GridLayout(2, 1, 0, 15));
        workspaceMatrixPanel.setOpaque(false);

        dynamicImagePanel = new JPanel(new BorderLayout());
        dynamicImagePanel.setBackground(TRON_GRID_BLUE);
        dynamicImagePanel.setBorder(BorderFactory.createLineBorder(TRON_CYAN, 2));

        illustrationImageLabel = new JLabel("DATA BLOCK", SwingConstants.CENTER);
        illustrationImageLabel.setForeground(TRON_WHITE);
        dynamicImagePanel.add(illustrationImageLabel, BorderLayout.CENTER);

        illustrationCaption = new JLabel("", SwingConstants.CENTER);
        illustrationCaption.setFont(new Font("Monospaced", Font.ITALIC, 11));
        illustrationCaption.setForeground(Color.LIGHT_GRAY);
        illustrationCaption.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        dynamicImagePanel.add(illustrationCaption, BorderLayout.SOUTH);
        workspaceMatrixPanel.add(dynamicImagePanel);

        JPanel informationHubPanel = new JPanel(new BorderLayout(0, 10));
        informationHubPanel.setOpaque(false);

        contentTextPane = new JTextPane();
        contentTextPane.setContentType("text/html");
        contentTextPane.setEditable(false);
        contentTextPane.setBackground(TRON_GRID_BLUE);
        contentTextPane.setBorder(BorderFactory.createLineBorder(TRON_ORANGE, 2));
        
        JScrollPane contentScroller = new JScrollPane(contentTextPane);
        contentScroller.setBorder(BorderFactory.createEmptyBorder());
        contentScroller.getViewport().setBackground(TRON_GRID_BLUE);
        informationHubPanel.add(contentScroller, BorderLayout.CENTER);

        JPanel hyperlinksGridTray = new JPanel(new GridLayout(2, 2, 10, 10));
        hyperlinksGridTray.setOpaque(false);

        // Buttons for interactive media
        JButton playAudioBtn = createTronActionAnchor("STREAM AUDIO TRACK", TRON_CYAN);
        playAudioBtn.addActionListener(e -> playAudioTrack("slide" + (currentSlide + 1) + ".wav"));
        
        JButton stopAudioBtn = createTronActionAnchor("CUT AUDIO TRACK", TRON_CORRUPT);
        stopAudioBtn.addActionListener(e -> stopAudioTrack());
        
        JButton playVideoBtn = createTronActionAnchor("LOAD VIDEO CIRCUIT", TRON_ORANGE);
        playVideoBtn.addActionListener(e -> launchExternalVideoCircuit());

        // Status indicators
        JPanel statusReadoutSubPanel = new JPanel(new GridLayout(2, 1));
        statusReadoutSubPanel.setOpaque(false);
        audioStatusLabel = new JLabel("Audio: Link Offline", SwingConstants.CENTER);
        audioStatusLabel.setFont(new Font("Monospaced", Font.BOLD, 11));
        audioStatusLabel.setForeground(TRON_WHITE);
        videoStatusLabel = new JLabel("Video: Ready to Sync", SwingConstants.CENTER);
        videoStatusLabel.setFont(new Font("Monospaced", Font.BOLD, 11));
        videoStatusLabel.setForeground(TRON_WHITE);
        statusReadoutSubPanel.add(audioStatusLabel);
        statusReadoutSubPanel.add(videoStatusLabel);

        hyperlinksGridTray.add(playAudioBtn);
        hyperlinksGridTray.add(stopAudioBtn);
        hyperlinksGridTray.add(playVideoBtn);
        hyperlinksGridTray.add(statusReadoutSubPanel);

        informationHubPanel.add(hyperlinksGridTray, BorderLayout.SOUTH);
        workspaceMatrixPanel.add(informationHubPanel);
        coreContainerPanel.add(workspaceMatrixPanel, BorderLayout.CENTER);
        return coreContainerPanel;
    }

    // Factory for styled buttons
    private JButton createTronActionAnchor(String text, Color identityColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Impact", Font.PLAIN, 12));
        btn.setBackground(TRON_GRID_BLUE);
        btn.setForeground(identityColor);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setBorder(new LineBorder(identityColor, 1));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { btn.setBackground(identityColor); btn.setForeground(TRON_BLACK); }
            @Override
            public void mouseExited(MouseEvent e) { btn.setBackground(TRON_GRID_BLUE); btn.setForeground(identityColor); }
        });
        return btn;
    }

    // Plays audio file associated with current slide
    private void playAudioTrack(String filename) {
        try {
            stopAudioTrack();
            File audioFile = new File(AUDIO_DIR + File.separator + filename);
            if (audioFile.exists()) {
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioFile);
                currentAudioClip = AudioSystem.getClip();
                currentAudioClip.open(audioStream);
                currentAudioClip.start();
                audioStatusLabel.setText("Audio: Streaming Active");
                audioStatusLabel.setForeground(TRON_CYAN);
            } else { audioStatusLabel.setText("Audio: Node Missing"); audioStatusLabel.setForeground(TRON_CORRUPT); }
        } catch (Exception ex) { audioStatusLabel.setText("Audio: Error"); audioStatusLabel.setForeground(TRON_CORRUPT); }
    }

    // Stops any active audio playback
    private void stopAudioTrack() {
        if (currentAudioClip != null && currentAudioClip.isRunning()) {
            currentAudioClip.stop();
            currentAudioClip.close();
        }
        audioStatusLabel.setText("Audio: Stream Offline");
        audioStatusLabel.setForeground(TRON_WHITE);
    }

    // Launches YouTube video URL in the default browser
    private void launchExternalVideoCircuit() {
        try {
            Desktop.getDesktop().browse(new URI(videoUrls[currentSlide]));
            videoStatusLabel.setText("Video: Circuit Synced");
            videoStatusLabel.setForeground(TRON_ORANGE);
        } catch (Exception ex) { videoStatusLabel.setText("Video: Link Failure"); videoStatusLabel.setForeground(TRON_CORRUPT); }
    }

    // Loads and updates the illustration image
    private void updateSlideImage(int index) {
        String path = IMAGE_DIR + File.separator + imageFilenames[index];
        File checkFile = new File(path);
        if (checkFile.exists()) {
            ImageIcon icon = new ImageIcon(path);
            Image img = icon.getImage().getScaledInstance(320, 180, Image.SCALE_SMOOTH);
            illustrationImageLabel.setIcon(new ImageIcon(img));
            illustrationImageLabel.setText("");
        } else {
            illustrationImageLabel.setIcon(null);
            illustrationImageLabel.setText("[ MATRIX ASSET MISSING ]");
        }
    }

    // Increments slide index and updates view
    @Override
    public void nextContent() {
        if (currentSlide < TOTAL_SLIDES - 1) {
            currentSlide++;
            synchronizeSlideLayout();
        }
    }

    // Decrements slide index and updates view
    @Override
    public void previousContent() {
        if (currentSlide > 0) {
            currentSlide--;
            synchronizeSlideLayout();
        }
    }

    // Updates all UI elements based on the current slide index
    private void synchronizeSlideLayout() {
        stopAudioTrack(); 
        titleLabel.setText(titles[currentSlide].toUpperCase());
        contentTextPane.setText(htmlContents[currentSlide]);
        updateSlideImage(currentSlide);
        illustrationCaption.setText(imageCaptions[currentSlide]);
        dynamicImagePanel.setBackground(imageBgColors[currentSlide]);
        videoStatusLabel.setText("Video: Circuit Idle");
        videoStatusLabel.setForeground(TRON_WHITE);
    }
}