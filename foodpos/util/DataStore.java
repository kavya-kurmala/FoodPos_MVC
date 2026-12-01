package com.foodpos.util;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;

/** Saves and loads all application data in one file (Java serialization). */
public class DataStore {

    private final Path file;

    public DataStore(String fileName) {
        this.file = Paths.get(fileName);
    }

    public boolean exists() {
        return Files.exists(file);
    }

    public void save(HashMap<String, Serializable> data) throws IOException {
        Path tmp = Paths.get(file.toString() + ".tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(tmp))) {
            out.writeObject(data);
        }
        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
    }

    @SuppressWarnings("unchecked")
    public HashMap<String, Serializable> load() throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
            return (HashMap<String, Serializable>) in.readObject();
        }
    }

    /** Moves an unreadable data file aside so it is never overwritten silently. */
    public void backupCorruptFile() throws IOException {
        Files.move(file, Paths.get(file.toString() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
    }
}
