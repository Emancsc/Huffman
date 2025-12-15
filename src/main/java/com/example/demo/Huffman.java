package com.example.demo;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.*;

public class Huffman extends Application {

    private TextArea frequencyArea = new TextArea();
    private TextArea headerArea = new TextArea();
    private TextArea codesArea = new TextArea();
    private TextArea logArea = new TextArea();
    private Button compressBtn = new Button("Compress");
    private Button decompressBtn = new Button("Decompress");
    private Label statusLabel = new Label("Ready");

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Huffman Coding Compressor");

        // Setup UI components
        frequencyArea.setEditable(false);
        frequencyArea.setStyle("-fx-font-family: monospace;");
        frequencyArea.setPromptText("Frequency table will appear here");

        headerArea.setEditable(false);
        headerArea.setStyle("-fx-font-family: monospace;");
        headerArea.setPromptText("Header information will appear here");

        codesArea.setEditable(false);
        codesArea.setStyle("-fx-font-family: monospace;");
        codesArea.setPromptText("Huffman codes will appear here");

        logArea.setEditable(false);

        // Layout
        VBox root = new VBox(10);
        root.setPadding(new javafx.geometry.Insets(10));

        HBox buttonBox = new HBox(10, compressBtn, decompressBtn);
        buttonBox.setPadding(new javafx.geometry.Insets(10));

        // Add tabs for better organization
        TabPane tabPane = new TabPane();
        Tab freqTab = new Tab("Frequency Table", frequencyArea);
        Tab headerTab = new Tab("Header Info", headerArea);
        Tab codesTab = new Tab("Huffman Codes", codesArea);
        Tab logTab = new Tab("Log", logArea);
        tabPane.getTabs().addAll(freqTab, headerTab, codesTab, logTab);

        root.getChildren().addAll(tabPane, buttonBox, statusLabel);

        // Event handlers
        compressBtn.setOnAction(e -> handleCompress(primaryStage));
        decompressBtn.setOnAction(e -> handleDecompress(primaryStage));

        primaryStage.setScene(new Scene(root, 800, 600));
        primaryStage.show();
    }

    private void handleCompress(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        File inputFile = fileChooser.showOpenDialog(stage);
        if (inputFile == null) return;

        FileChooser saveChooser = new FileChooser();
        saveChooser.setInitialFileName(inputFile.getName() + ".huff");
        File outputFile = saveChooser.showSaveDialog(stage);
        if (outputFile == null) return;

        try {
            HuffmanCompressor compressor = new HuffmanCompressor();
            compressor.compress(inputFile, outputFile);

            // Display information
            displayCompressionInfo(inputFile, outputFile, compressor);

            logArea.appendText("Compression successful!\nSaved to: " + outputFile.getName() + "\n");
            statusLabel.setText("Compression completed");
        } catch (IOException e) {
            logArea.appendText("Compression failed: " + e.getMessage() + "\n");
            statusLabel.setText("Compression failed");
        }
    }

    private void handleDecompress(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Huffman Files", "*.huff"));
        File inputFile = fileChooser.showOpenDialog(stage);
        if (inputFile == null) return;

        String originalName = inputFile.getName().replace(".huff", "");
        FileChooser saveChooser = new FileChooser();
        saveChooser.setInitialFileName(originalName);
        File outputFile = saveChooser.showSaveDialog(stage);
        if (outputFile == null) return;

        try {
            HuffmanCompressor compressor = new HuffmanCompressor();
            compressor.decompress(inputFile, outputFile);

            // Display information
            displayDecompressionInfo(inputFile, outputFile, compressor);

            logArea.appendText("Decompression successful!\nSaved to: " + outputFile.getName() + "\n");
            statusLabel.setText("Decompression completed");
        } catch (IOException e) {
            logArea.appendText("Decompression failed: " + e.getMessage() + "\n");
            statusLabel.setText("Decompression failed");
        } catch (IllegalArgumentException e) {
            logArea.appendText("Error: " + e.getMessage() + "\n");
            statusLabel.setText("Invalid compressed file");
        }
    }

    private void displayCompressionInfo(File inputFile, File outputFile, HuffmanCompressor compressor) {
        // Display frequency table
        frequencyArea.clear();
        for (int i = 0; i < 256; i++) {
            if (compressor.frequencies[i] > 0) {
                frequencyArea.appendText(String.format("Byte %3d (0x%02X): %6d occurrences\n",
                        i, i, compressor.frequencies[i]));
            }
        }

        // Display header info
        headerArea.clear();
        headerArea.appendText("Original file size: " + inputFile.length() + " bytes\n");
        headerArea.appendText("Compressed file size: " + outputFile.length() + " bytes\n");
        headerArea.appendText("Compression ratio: " +
                String.format("%.2f", (1 - (double)outputFile.length()/inputFile.length())*100) + "%\n");

        // Display Huffman codes
        codesArea.clear();
        for (int i = 0; i < 256; i++) {
            if (compressor.codes[i] != null) {
                codesArea.appendText(String.format("Byte %3d: %-15s\n", i, compressor.codes[i]));
            }
        }
    }

    private void displayDecompressionInfo(File inputFile, File outputFile, HuffmanCompressor compressor) {
        // Display frequency table from compressed file
        frequencyArea.clear();
        for (int i = 0; i < 256; i++) {
            if (compressor.frequencies[i] > 0) {
                frequencyArea.appendText(String.format("Byte %3d (0x%02X): %6d occurrences\n",
                        i, i, compressor.frequencies[i]));
            }
        }

        // Display header info
        headerArea.clear();
        headerArea.appendText("Compressed file size: " + inputFile.length() + " bytes\n");
        headerArea.appendText("Decompressed file size: " + outputFile.length() + " bytes\n");

        // Display Huffman codes used
        codesArea.clear();
        for (int i = 0; i < 256; i++) {
            if (compressor.codes[i] != null) {
                codesArea.appendText(String.format("Byte %3d: %-15s\n", i, compressor.codes[i]));
            }
        }
    }
}

class HuffmanCompressor {
    int[] frequencies = new int[256];
    String[] codes = new String[256];

    static class HuffmanNode implements Comparable<HuffmanNode> {
        byte data;
        int frequency;
        HuffmanNode left, right;

        HuffmanNode(byte data, int frequency) {
            this.data = data;
            this.frequency = frequency;
        }

        @Override
        public int compareTo(HuffmanNode other) {
            return other.frequency - this.frequency;
        }
    }

    static class BitOutputStream {
        private OutputStream out;
        private int currentByte;
        private int numBitsFilled;

        BitOutputStream(OutputStream out) {
            this.out = out;
        }

        void writeBit(int bit) throws IOException {
            currentByte = (currentByte << 1) | bit;
            if (++numBitsFilled == 8) {
                out.write(currentByte);
                currentByte = 0;
                numBitsFilled = 0;
            }
        }

        void writeBits(String bits) throws IOException {
            for (char c : bits.toCharArray()) {
                writeBit(c == '1' ? 1 : 0);
            }
        }

        void flush() throws IOException {
            while (numBitsFilled != 0) {
                writeBit(0);
            }
            out.flush();
        }
    }

    static class BitInputStream {
        private InputStream in;
        private int currentByte;
        private int numBitsRemaining;

        BitInputStream(InputStream in) {
            this.in = in;
        }

        int readBit() throws IOException {
            if (numBitsRemaining == 0) {
                currentByte = in.read();
                if (currentByte == -1) return -1;
                numBitsRemaining = 8;
            }
            return (currentByte >> --numBitsRemaining) & 1;
        }
    }

    public void compress(File inputFile, File outputFile) throws IOException {
        // Read input file
        byte[] fileData = readFile(inputFile);

        // Build frequency table
        for (byte b : fileData) frequencies[b & 0xFF]++;

        // Build Huffman tree
        HuffmanNode root = buildTree();

        // Generate codes
        generateCodes(root, "");

        // Write compressed file
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(outputFile))) {
            // Write header (frequency table)
            for (int freq : frequencies) out.writeInt(freq);

            // Write compressed data
            BitOutputStream bitOut = new BitOutputStream(out);
            for (byte b : fileData) bitOut.writeBits(codes[b & 0xFF]);
            bitOut.flush();
        }
    }

    public void decompress(File inputFile, File outputFile) throws IOException {
        try (DataInputStream in = new DataInputStream(new FileInputStream(inputFile))) {
            for (int i = 0; i < 256; i++) frequencies[i] = in.readInt();

            HuffmanNode root = buildTree();

            // فك الضغط
            try (OutputStream out = new FileOutputStream(outputFile)) {
                BitInputStream bitIn = new BitInputStream(in);
                HuffmanNode current = root;

                while (true) {
                    int bit = bitIn.readBit();
                    if (bit == -1) break;

                    current = (bit == 0) ? current.left : current.right;

                    if (current.left == null && current.right == null) {
                        out.write(current.data);
                        current = root;
                    }
                }
            }
        }
    }
    private HuffmanNode buildTree() {
        MinHeap heap = new MinHeap(256);

        for (int i = 0; i < 256; i++) {
            if (frequencies[i] > 0) {
                heap.insert(new HuffmanNode((byte)i, frequencies[i]));
            }
        }

        if (heap.size() == 1) {
            HuffmanNode node = heap.extractMin();
            HuffmanNode parent = new HuffmanNode((byte)0, node.frequency);
            parent.left = node;
            return parent;
        }

        while (heap.size() > 1) {
            HuffmanNode left = heap.extractMin();
            HuffmanNode right = heap.extractMin();

            HuffmanNode parent = new HuffmanNode((byte)0, left.frequency + right.frequency);
            parent.left = left;
            parent.right = right;

            heap.insert(parent);
        }

        return heap.extractMin();
    }
    private void generateCodes(HuffmanNode node, String code) {
        if (node.left == null && node.right == null) {
            codes[node.data & 0xFF] = code;
            return;
        }
        generateCodes(node.left, code + "0");
        generateCodes(node.right, code + "1");
    }
    private byte[] readFile(File file) throws IOException {
        byte[] data = new byte[(int)file.length()];
        try (FileInputStream in = new FileInputStream(file)) {
            in.read(data);
        }
        return data;
    }
}

class MinHeap {
    private HuffmanCompressor.HuffmanNode[] heap;
    private int size;

    MinHeap(int capacity) {
        heap = new HuffmanCompressor.HuffmanNode[capacity];
        size = 0;
    }

    void insert(HuffmanCompressor.HuffmanNode node) {
        heap[size] = node;
        heapifyUp(size);
        size++;
    }

    HuffmanCompressor.HuffmanNode extractMin() {
        HuffmanCompressor.HuffmanNode min = heap[0];
        heap[0] = heap[size - 1];
        size--;
        heapifyDown(0);
        return min;
    }

    int size() {
        return size;
    }

    private void heapifyUp(int index) {
        while (index > 0 && heap[parent(index)].frequency > heap[index].frequency) {
            swap(index, parent(index));
            index = parent(index);
        }
    }

    private void heapifyDown(int index) {
        int smallest = index;
        int left = leftChild(index);
        int right = rightChild(index);

        if (left < size && heap[left].frequency < heap[smallest].frequency) {
            smallest = left;
        }
        if (right < size && heap[right].frequency < heap[smallest].frequency) {
            smallest = right;
        }

        if (smallest != index) {
            swap(index, smallest);
            heapifyDown(smallest);
        }
    }

    private int parent(int i) { return (i - 1) / 2; }
    private int leftChild(int i) { return 2 * i + 1; }
    private int rightChild(int i) { return 2 * i + 2; }

    private void swap(int i, int j) {
        HuffmanCompressor.HuffmanNode temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }
}