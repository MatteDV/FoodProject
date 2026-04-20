package it.unisalento.foodproject.service;

import ai.onnxruntime.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
//import javax.annotation.PostConstruct;
import jakarta.annotation.PostConstruct;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.io.IOException;
import org.springframework.core.io.ClassPathResource;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import it.unisalento.foodproject.exceptions.FoodNotRecognizedException;

@Service
public class FoodRecognitionService {

    // Soglia minima di confidenza (10%) per considerare il riconoscimento valido
    private static final float CONFIDENCE_THRESHOLD = 0.1f;

    private OrtEnvironment env;
    private OrtSession inceptionSession;
    private OrtSession efficientNetSession;
    private OrtSession resNetSession;

    private final List<String> classLabels = Arrays.asList(
        "apple_pie", "baby_back_ribs", "baklava", "beef_carpaccio", "beef_tartare",
        "beet_salad", "beignets", "bibimbap", "bread_pudding", "breakfast_burrito",
        "bruschetta", "caesar_salad", "cannoli", "caprese_salad", "carrot_cake",
        "ceviche", "cheesecake", "cheese_plate", "chicken_curry", "chicken_quesadilla",
        "chicken_wings", "chocolate_cake", "chocolate_mousse", "churros", "clam_chowder",
        "club_sandwich", "crab_cakes", "creme_brulee", "croque_madame", "cup_cakes",
        "deviled_eggs", "donuts", "dumplings", "edamame", "eggs_benedict",
        "escargots", "falafel", "filet_mignon", "fish_and_chips", "foie_gras",
        "french_fries", "french_onion_soup", "french_toast", "fried_calamari", "fried_rice",
        "frozen_yogurt", "garlic_bread", "gnocchi", "greek_salad", "grilled_cheese_sandwich",
        "grilled_salmon", "guacamole", "gyoza", "hamburger", "hot_and_sour_soup",
        "hot_dog", "huevos_rancheros", "hummus", "ice_cream", "lasagna",
        "lobster_bisque", "lobster_roll_sandwich", "macaroni_and_cheese", "macarons", "miso_soup",
        "mussels", "nachos", "omelette", "onion_rings", "oysters",
        "pad_thai", "paella", "pancakes", "panna_cotta", "peking_duck",
        "pho", "pizza", "pork_chop", "poutine", "prime_rib",
        "pulled_pork_sandwich", "ramen", "ravioli", "red_velvet_cake", "risotto",
        "samosa", "sashimi", "scallops", "seaweed_salad", "shrimp_and_grits",
        "spaghetti_bolognese", "spaghetti_carbonara", "spring_rolls", "steak", "strawberry_shortcake",
        "sushi", "tacos", "takoyaki", "tiramisu", "tuna_tartare", 
        "waffles"
    );

    @PostConstruct
    public void init() throws OrtException, IOException {
        // Inizializza l'ambiente ONNX
        env = OrtEnvironment.getEnvironment();
        OrtSession.SessionOptions opts = new OrtSession.SessionOptions();

        // Leggi i modelli direttamente dal JAR come array di byte
        byte[] inceptionModel = new ClassPathResource("/models/inceptionv3.onnx").getInputStream().readAllBytes();
        byte[] effNetModel = new ClassPathResource("/models/efficientnetv2m.onnx").getInputStream().readAllBytes();
        byte[] resNetModel = new ClassPathResource("/models/resnet50.onnx").getInputStream().readAllBytes();
        // Inizializza le sessioni ONNX passando l'array di byte
        inceptionSession = env.createSession(inceptionModel, opts);
        efficientNetSession = env.createSession(effNetModel, opts);
        resNetSession = env.createSession(resNetModel, opts);
    }

    public String recognizeFood(MultipartFile file) throws Exception {
        // 1. Leggi l'immagine
        BufferedImage originalImage = ImageIO.read(file.getInputStream());
        if (originalImage == null) {
            throw new IllegalArgumentException("File immagine non valido");
        }

        // 2. Esegui la predizione con InceptionV3 (299x299, normalizzazione inception [-1, 1])
        float[] inceptionPred = predict(inceptionSession, originalImage, 299, true);

        // 3. Esegui la predizione con EfficientNetV2 (300x300, nessuna normalizzazione [0, 255])
        float[] effNetPred = predict(efficientNetSession, originalImage, 300, false);

        // 4. Esegui la predizione con ResNet50 (224x224, nessuna normalizzazione [0, 255])
        float[] resNetPred = predict(resNetSession, originalImage, 224, false);

        // 5. Calcola la media (Ensemble)
        float[] avgPred = new float[classLabels.size()];
        int bestIndex = 0;
        float maxProb = -1.0f;

        for (int i = 0; i < classLabels.size(); i++) {
            avgPred[i] = (inceptionPred[i] + effNetPred[i] + resNetPred[i]) / 3.0f;
            
            // Trova la classe con probabilità più alta
            if (avgPred[i] > maxProb) {
                maxProb = avgPred[i];
                bestIndex = i;
            }
        }

        // 6. Controlla se la confidenza è sopra la soglia
        if (maxProb < CONFIDENCE_THRESHOLD) {
            throw new FoodNotRecognizedException(
                "Nessun cibo riconosciuto!" + "\n" + "Confidenza troppo bassa: " + String.format("%.1f%%", maxProb * 100),
                maxProb
            );
        }

        // 7. Restituisci il nome del cibo
        return classLabels.get(bestIndex);
    }

    private float[] predict(OrtSession session, BufferedImage image, int targetSize, boolean isInception) throws OrtException {
        // Ridimensiona ed estrai i pixel in un tensore [1][Altezza][Larghezza][Canali RGB]
        float[][][][] tensorData = preprocessImage(image, targetSize, isInception);

        // Crea il tensore ONNX
        try (OnnxTensor tensor = OnnxTensor.createTensor(env, tensorData)) {
            // Trova il nome del nodo di input del modello (dinamico)
            String inputName = session.getInputNames().iterator().next();
            
            // Esegui l'inferenza
            try (OrtSession.Result result = session.run(Collections.singletonMap(inputName, tensor))) {
                // Estrai i risultati (array bidimensionale: [batch_size][num_classes])
                float[][] output = (float[][]) result.get(0).getValue();
                return output[0]; // Restituisce le probabilità della prima immagine
            }
        }
    }

    private float[][][][] preprocessImage(BufferedImage img, int size, boolean isInception) {
        // A. Ridimensionamento
        Image scaledImage = img.getScaledInstance(size, size, Image.SCALE_SMOOTH);
        BufferedImage resizedImage = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = resizedImage.createGraphics();
        g2d.drawImage(scaledImage, 0, 0, null);
        g2d.dispose();

        // B. Estrazione pixel (Formato NHWC: Batch, Height, Width, Channels)
        float[][][][] tensor = new float[1][size][size][3];

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int rgb = resizedImage.getRGB(x, y);
                // Estrai i canali (ignorando l'Alpha)
                float r = (rgb >> 16) & 0xFF;
                float g = (rgb >> 8) & 0xFF;
                float b = rgb & 0xFF;

                if (isInception) {
                    // Normalizzazione come 'inception_v3.preprocess_input' in Keras: (x / 127.5) - 1.0
                    tensor[0][y][x][0] = (r / 127.5f) - 1.0f;
                    tensor[0][y][x][1] = (g / 127.5f) - 1.0f;
                    tensor[0][y][x][2] = (b / 127.5f) - 1.0f;
                } else {
                    // EfficientNetV2 in Keras gestisce la scalatura internamente, prende input [0, 255]
                    tensor[0][y][x][0] = r;
                    tensor[0][y][x][1] = g;
                    tensor[0][y][x][2] = b;
                }
            }
        }
        return tensor;
    }
}
