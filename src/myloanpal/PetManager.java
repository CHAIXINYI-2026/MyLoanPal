package myloanpal;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Keeps all pets in a plain array with a counter, and saves and loads
 * them from data/pets.txt. Each student has one pet.
 */
public class PetManager {
    private static final String DEFAULT_FILE = "data/pets.txt";
    private static final int MAX_PETS = 100;

    private String file;
    private Pet[] pets = new Pet[MAX_PETS];
    private int count = 0;

    /** Uses the normal data file. */
    public PetManager() {
        this.file = DEFAULT_FILE;
    }

    /** Uses another file, for tests. */
    public PetManager(String file) {
        this.file = file;
    }
    public int getCount() {
        return count;
    }

    public Pet get(int index) {
        return pets[index];
    }

    /** Finds the pet of one student, or returns null if there is none. */
    public Pet findByUserId(String userId) {
        for (int i = 0; i < count; i++) {
            if (pets[i].getUserId().equals(userId)) {
                return pets[i];
            }
        }
        return null;
    }

    /** Adds a pet. A student can have only one pet, and the array has a fixed size. */
    public void add(Pet pet) throws InvalidInputException {
        if (count >= pets.length) {
            throw new InvalidInputException("The pet list is full.");
        }
        if (findByUserId(pet.getUserId()) != null) {
            throw new InvalidInputException("Student " + pet.getUserId() + " already has a pet.");
        }
        pets[count] = pet;
        count++;
    }

    /** Removes the pet of one student and shifts the later pets left. */
    public boolean remove(String userId) {
        for (int i = 0; i < count; i++) {
            if (pets[i].getUserId().equals(userId)) {
                for (int j = i; j < count - 1; j++) {
                    pets[j] = pets[j + 1];
                }
                pets[count - 1] = null;
                count--;
                return true;
            }
        }
        return false;
    }

    /** Loads the pets from pets.txt. A missing file means no pets yet. Bad lines are skipped. */
    public void load() {
        count = 0;
        File file = new File(this.file);
        if (!file.exists()) {
            return;
        }
        try {
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                try {
                    add(Pet.fromLine(line));
                } catch (InvalidInputException e) {
                    System.out.println("Skipped a bad line in pets.txt: " + e.getMessage());
                }
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Could not read pets.txt: " + e.getMessage());
        }
    }

    /** Saves every pet to pets.txt, one line each, replacing the old content. */
    public void save() {
        try {
            new File("data").mkdirs();
            PrintWriter writer = new PrintWriter(new FileWriter(file));
            for (int i = 0; i < count; i++) {
                writer.println(pets[i].toLine());
            }
            writer.close();
        } catch (IOException e) {
            System.out.println("Could not save pets.txt: " + e.getMessage());
        }
    }
}