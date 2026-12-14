package cyberbantay;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DormTest {

    /** A Random whose nextDouble() always returns the same number, so attacks are predictable. */
    static Random fixedRoll(double roll) {
        return new Random(1) {
            @Override
            public double nextDouble() {
                return roll;
            }
        };
    }

    private Dorm dorm;

    @BeforeEach
    void setUp() {
        dorm = new Dorm(fixedRoll(0.0)); // every attack gets through
        dorm.addMoney(5_000);
    }

    @Test
    void chanceIs60PercentOr20WithTheDefenseAndHalfIfReady() {
        assertEquals(0.60, dorm.chance(Halimaw.DDOSWENDE), 1e-9);
        assertTrue(dorm.buyDefense(Halimaw.DDOSWENDE));
        assertEquals(0.20, dorm.chance(Halimaw.DDOSWENDE), 1e-9);
        dorm.setReady(Halimaw.DDOSWENDE);
        assertEquals(0.10, dorm.chance(Halimaw.DDOSWENDE), 1e-9);
        assertEquals(0.60, dorm.chance(Halimaw.TIKBALINK), 1e-9);
    }

    @Test
    void buyingCostsMoneyAndCannotBeDoneTwiceOrWithoutMoney() {
        assertTrue(dorm.buyDefense(Halimaw.SQLIGBIN));
        assertEquals(5_000 - 900, dorm.getMoney());
        assertFalse(dorm.buyDefense(Halimaw.SQLIGBIN));
        Dorm poor = new Dorm(new Random(1));
        poor.addMoney(500);
        assertFalse(poor.buyDefense(Halimaw.DDOSWENDE));
        assertEquals(500, poor.getMoney());
    }

    @Test
    void anAttackThatGetsThroughDamagesTheRightKindOfDevice() {
        for (Halimaw halimaw : Halimaw.values()) {
            Device hit = dorm.attack(halimaw);
            assertNotNull(hit);
            assertTrue(halimaw.getTarget().isInstance(hit), halimaw.getName());
        }
        assertEquals(100 - 6 * Dorm.BREACH_PENALTY, dorm.getScore());
    }

    @Test
    void aBlockedAttackChangesNothing() {
        Dorm safe = new Dorm(fixedRoll(0.99));
        assertNull(safe.attack(Halimaw.MANGKUKULOCK));
        assertEquals(100, safe.getScore());
    }

    @Test
    void theRightFixRepairsTheDeviceAndTheWrongOneDoesNot() {
        Device hit = dorm.attack(Halimaw.DDOSWENDE);
        assertEquals("OFFLINE", hit.getStatus());
        assertFalse(dorm.fix(hit, Halimaw.DDOSWENDE, Fix.PATCH));
        assertEquals(100 - Dorm.DAMAGE, hit.getIntegrity());
        assertTrue(dorm.fix(hit, Halimaw.DDOSWENDE, Fix.BLOCK_TRAFFIC));
        assertEquals(100, hit.getIntegrity());
        assertEquals("OK", hit.getStatus());
        assertEquals(100 - Dorm.BREACH_PENALTY + Dorm.FIX_BONUS, dorm.getScore());
    }

    @Test
    void fourUnfixedHitsDestroyTheLaptop() {
        for (int i = 0; i < 4; i++) {
            assertFalse(dorm.isLaptopLost());
            dorm.attack(Halimaw.MANGKUKULOCK);
        }
        assertTrue(dorm.isLaptopLost());
    }

    @Test
    void scoreNeverGoesBelowZero() {
        for (int i = 0; i < 20; i++) {
            dorm.attack(Halimaw.TIKBALINK);
        }
        assertEquals(0, dorm.getScore());
    }

    @Test
    void eachDeviceShowsItsOwnKindOfDamage() {
        Device router = new Router("Wi-Fi Router");
        Device laptop = new Laptop("Laptop");
        Device phone = new Gadget("Phone");
        router.takeDamage(Halimaw.KAPREFORCE, 10);
        laptop.takeDamage(Halimaw.MANGKUKULOCK, 10);
        phone.takeDamage(Halimaw.MANANANGGALWARE, 10);
        assertEquals("HIJACKED", router.getStatus());
        assertEquals("ENCRYPTED", laptop.getStatus());
        assertEquals("INFECTED", phone.getStatus());
    }

    @Test
    void integrityStaysBetween0And100() {
        Device laptop = new Laptop("Laptop");
        laptop.takeDamage(Halimaw.SQLIGBIN, 500);
        assertEquals(0, laptop.getIntegrity());
        assertEquals("DATA LEAKED", laptop.getStatus());
        laptop.repair(500);
        assertEquals(100, laptop.getIntegrity());
        assertThrows(IllegalArgumentException.class, () -> laptop.takeDamage(Halimaw.SQLIGBIN, -1));
    }
}
