package cardgame.ai;

import cardgame.core.Enemy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EncounterCatalogTest {

    @Test
    void defaultCatalogContainsThreeConfiguredTowerFloors() {
        EncounterCatalog catalog = new EncounterCatalog();

        assertEquals(3, catalog.getTotalEncounters());

        Enemy floor1 = catalog.createEncounter(0);
        Enemy floor2 = catalog.createEncounter(1);
        Enemy floor3 = catalog.createEncounter(2);

        assertEquals("Goblin Raider", floor1.getName());
        assertEquals(28, floor1.getMaxHp());
        assertEquals("Aggressive", floor1.getAi().getStrategyName());

        assertEquals("Iron Automaton", floor2.getName());
        assertEquals(38, floor2.getMaxHp());
        assertEquals("Defensive", floor2.getAi().getStrategyName());

        assertEquals("Ashen Drake", floor3.getName());
        assertEquals(50, floor3.getMaxHp());
        assertEquals("Pattern Cycle", floor3.getAi().getStrategyName());
    }

    @Test
    void createEncounterReturnsFreshIndependentEnemyInstances() {
        EncounterCatalog catalog = new EncounterCatalog();

        Enemy first = catalog.createEncounter(0);
        first.takeDamage(15);

        Enemy second = catalog.createEncounter(0);

        assertNotSame(first, second);
        assertEquals(13, first.getHp());
        assertEquals(28, second.getHp());
    }

    @Test
    void isFinalEncounterIdentifiesLastFloorCorrectly() {
        EncounterCatalog catalog = new EncounterCatalog();

        assertFalse(catalog.isFinalEncounter(0));
        assertFalse(catalog.isFinalEncounter(1));
        assertTrue(catalog.isFinalEncounter(2));
    }

    @Test
    void customCatalogSupportsInjectingAlternateTowerEncounters() {
        EncounterCatalog custom = new EncounterCatalog(List.of(
                () -> new Enemy("Slime Scout", 15, new AggressiveAI(4))
        ));

        assertEquals(1, custom.getTotalEncounters());
        assertTrue(custom.isFinalEncounter(0));
        assertEquals("Slime Scout", custom.createEncounter(0).getName());
    }

    @Test
    void invalidIndexOrEmptyCatalogThrowsIllegalArgumentException() {
        EncounterCatalog catalog = new EncounterCatalog();

        assertThrows(IllegalArgumentException.class, () -> catalog.createEncounter(-1));
        assertThrows(IllegalArgumentException.class, () -> catalog.createEncounter(3));
        assertThrows(IllegalArgumentException.class, () -> new EncounterCatalog(List.of()));
    }
}