package cyberbantay;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {

    @Test
    void nightsGrowFromThreeAttacksToSevenAndHardAddsOne() {
        Game easy = new Game(1, false);
        Game hard = new Game(1, true);
        assertEquals(3, easy.attacksForNight(1));
        assertEquals(7, easy.attacksForNight(Game.NIGHTS));
        assertEquals(8, hard.attacksForNight(Game.NIGHTS));
    }

    @Test
    void attacksAreSpreadFromMidnightToFourAm() {
        Game game = new Game(5, false);
        game.startNight();
        int total = 0;
        for (int hour = 0; hour < Game.HOURS; hour++) {
            total += game.attacksAt(hour).size();
        }
        assertEquals(game.attacksForNight(1), total);
        assertEquals("12:00 AM", Game.clock(0));
        assertEquals("4:00 AM", Game.clock(4));
    }

    @Test
    void hardModeGivesLessMoney() {
        Game easy = new Game(3, false);
        Game hard = new Game(3, true);
        easy.startNight();
        hard.startNight();
        assertEquals(Game.EASY_ALLOWANCE, easy.getDorm().getMoney());
        assertEquals(Game.HARD_ALLOWANCE, hard.getDorm().getMoney());
    }

    @Test
    void startingTheSameNightTwiceDoesNotPayTwice() {
        Game game = new Game(3, false);
        game.startNight();
        game.startNight();
        assertEquals(Game.EASY_ALLOWANCE, game.getDorm().getMoney());
    }

    @Test
    void theSameSeedPlaysTheSameGame() {
        Game a = playCarefully(new Game(42, true));
        Game b = playCarefully(new Game(42, true));
        assertEquals(a.getNight(), b.getNight());
        assertEquals(a.getDorm().getScore(), b.getDorm().getScore());
    }

    @Test
    void survivingAllFiveNightsWins() {
        int wins = 0;
        for (int seed = 0; seed < 20; seed++) {
            Game game = playCarefully(new Game(seed, false));
            assertTrue(game.isOver());
            assertEquals(game.getNight() > Game.NIGHTS, game.isWon());
            wins += game.isWon() ? 1 : 0;
        }
        assertTrue(wins > 0, "a careful player should win");
    }

    @Test
    void aSavedGameLoadsWithTheSameState() throws IOException {
        Game game = new Game(7, false);
        game.startNight();
        game.getDorm().buyDefense(Halimaw.MANANANGGALWARE);
        File file = File.createTempFile("cyberbantay", ".sav");
        try {
            game.save(file.getPath());
            Game loaded = Game.load(file.getPath());
            assertEquals(game.getDorm().getMoney(), loaded.getDorm().getMoney());
            assertTrue(loaded.getDorm().hasDefense(Halimaw.MANANANGGALWARE));
            assertEquals(game.getAttacks(), loaded.getAttacks());
        } finally {
            file.delete();
        }
    }

    @Test
    void loadingAMissingFileFails() {
        assertThrows(IOException.class, () -> Game.load("no-such-file.sav"));
    }

    @Test
    void theConsoleRejectsBadInput() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ConsoleUI ui = ui("abc\n-5\n9\n3\n", output);
        assertEquals(3, ui.askNumber("> ", 0, 4));
        assertTrue(output.toString().contains("Please enter a number from 0 to 4"));
    }

    @Test
    void aWholeGameCanBePlayedThroughTheConsole() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ui("1\n2\n42\n" + "0\n4\n0\n".repeat(1000), output).run();
        String text = output.toString();
        assertTrue(text.contains("Hard mode, seed 42"));
        assertTrue(text.contains("NIGHT 1/" + Game.NIGHTS));
        assertTrue(text.contains("12:00 AM"));
        assertTrue(text.contains("GAME OVER") || text.contains("YOU WIN"));
        assertTrue(text.contains("Sleep well"));
    }

    @Test
    void typingQDuringAGameGoesBackToTheMainMenu() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ui("1\n1\n42\nq\ny\n0\n", output).run();
        String text = output.toString();
        assertTrue(text.contains("NIGHT 1/" + Game.NIGHTS));
        assertTrue(text.contains("You left the game. Back to the main menu."));
        assertTrue(text.contains("Sleep well"));
    }

    @Test
    void answeringNoToQuitKeepsPlaying() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ui("1\n1\n42\nq\nn\nq\ny\nq\ny\n", output).run();
        String text = output.toString();
        // the first q is cancelled, the second leaves the game, the third closes the program
        assertTrue(text.contains("You left the game."));
        assertTrue(text.contains("Close CyberBantay?"));
        assertTrue(text.contains("Sleep well"));
    }

    @Test
    void theHalimawGuideDescribesEveryAttackAndDefense() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ui("4\n0\n", output).run();
        String text = output.toString();
        for (Halimaw h : Halimaw.values()) {
            assertTrue(text.contains(h.getName().toUpperCase() + " (" + h.getAttack() + ")"));
            assertTrue(text.contains(h.getDescription()));
            assertTrue(text.contains(h.getDefenseInfo()));
        }
    }

    @Test
    void theToolkitEncryptsFromTheMainMenu() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ui("3\n1\n1\nABC\n3\n0\n0\n", output).run();
        assertTrue(output.toString().contains("Result: DEF"));
    }

    // ----- helpers -----

    private static ConsoleUI ui(String input, ByteArrayOutputStream output) {
        return new ConsoleUI(new ByteArrayInputStream(input.getBytes()), new PrintStream(output, true));
    }

    /** Buys every defense it can afford and always picks the right fix. */
    static Game playCarefully(Game game) {
        Dorm dorm = game.getDorm();
        while (!game.isOver()) {
            game.startNight();
            for (Halimaw h : Halimaw.values()) {
                dorm.buyDefense(h);
            }
            for (int hour = 0; hour < Game.HOURS && !game.isOver(); hour++) {
                for (Halimaw h : game.attacksAt(hour)) {
                    Device hit = game.attack(h);
                    if (hit != null && !game.isOver()) {
                        dorm.fix(hit, h, h.getFix());
                    }
                }
            }
            if (!game.isOver()) {
                game.endNight();
            }
        }
        return game;
    }
}
