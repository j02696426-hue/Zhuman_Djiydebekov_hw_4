import java.util.Random;

public class Juman_Djiydebekov_hw_4 {
    public static int bossHealth = 700;
    public static int bossDamage = 50;
    public static String bossDefence;
    public static boolean bossStunned = false;

    // Герои из оригинала + новые
    public static int[] heroesHealth = {290, 270, 250, 220, 400, 260, 280, 270};
    public static int[] heroesDamage = {20, 15, 10, 0, 5, 15, 0, 25};
    public static String[] heroesAttackType = {
            "⚔ Physical", "🔮 Magical", "🎯 Kinetic", "🩺 Medic", "🪨 Golem", "🍀 Lucky", "⚗ Witcher", "⚡ Thor"
    };

    public static int roundNumber;
    public static String message;

    public static void main(String[] args) {
        printStatistics();
        while (!isGameOver()) {
            playRound();
        }
    }

    public static boolean isGameOver() {
        if (bossHealth <= 0) {
            System.out.println("\n🎉 HEROES WON THE BATTLE!!! 🎉");
            return true;
        }
        boolean allHeroesDead = true;
        for (int health : heroesHealth) {
            if (health > 0) {
                allHeroesDead = false;
                break;
            }
        }
        if (allHeroesDead) {
            System.out.println("\n💀 BOSS WON!!! All heroes have fallen...");
            return true;
        }
        return false;
    }

    public static void playRound() {
        roundNumber++;
        System.out.println("\n================ ROUND " + roundNumber + " ================");
        chooseBossDefence();
        bossAttacks();
        medicHeal();
        witcherRevive();
        heroesAttack();
        printStatistics();
    }

    public static void chooseBossDefence() {
        Random random = new Random();
        int randomIndex = random.nextInt(3); // только среди боевых героев
        bossDefence = heroesAttackType[randomIndex];
        System.out.println("🛡 Boss chose defence: " + bossDefence);
    }

    public static void heroesAttack() {
        Random random = new Random();
        message = null;
        bossStunned = false;

        for (int i = 0; i < heroesDamage.length; i++) {
            if (heroesHealth[i] > 0 && bossHealth > 0) {

                // Тор: шанс оглушить босса
                if (heroesAttackType[i].contains("Thor")) {
                    if (random.nextBoolean()) {
                        bossStunned = true;
                        System.out.println("⚡ Thor unleashed his thunder! Boss is stunned for 1 round!");
                    }
                }

                // Ведьмак и Медик не атакуют
                if (heroesAttackType[i].contains("Witcher") || heroesAttackType[i].contains("Medic")) continue;

                int damage = heroesDamage[i];
                if (bossDefence.equals(heroesAttackType[i])) {
                    int coefficient = random.nextInt(2, 11);
                    damage *= coefficient;
                    message = "💥 CRITICAL DAMAGE by " + heroesAttackType[i] + ": " + damage;
                }

                bossHealth -= damage;
                if (bossHealth < 0) bossHealth = 0;
            }
        }
    }

    public static void bossAttacks() {
        if (bossStunned) {
            System.out.println("😵 Boss is stunned and skips this round!");
            return;
        }

        int golemIndex = 4;
        int luckyIndex = 5;
        int totalSharedDamage = 0;
        Random random = new Random();

        for (int i = 0; i < heroesHealth.length; i++) {
            if (heroesHealth[i] > 0 && bossHealth > 0) {
                boolean isLucky = (i == luckyIndex && random.nextInt(100) < 25);
                if (isLucky) {
                    System.out.println("🍀 Lucky dodged the Boss’s attack!");
                    continue;
                }

                int damage = bossDamage;
                if (i != golemIndex && heroesHealth[golemIndex] > 0) {
                    int absorbed = bossDamage / 5;
                    totalSharedDamage += absorbed;
                    damage -= absorbed;
                }

                heroesHealth[i] -= damage;
                if (heroesHealth[i] < 0) heroesHealth[i] = 0;
            }
        }

        heroesHealth[golemIndex] -= totalSharedDamage;
        if (heroesHealth[golemIndex] < 0) heroesHealth[golemIndex] = 0;
    }

    public static void medicHeal() {
        int medicIndex = 3;
        if (heroesHealth[medicIndex] <= 0) return;

        for (int i = 0; i < heroesHealth.length; i++) {
            if (i != medicIndex && heroesHealth[i] > 0 && heroesHealth[i] < 100) {
                heroesHealth[i] += 50;
                if (heroesHealth[i] > 400) heroesHealth[i] = 400;
                System.out.println("🩺 Medic healed " + heroesAttackType[i] + " (+50 HP)");
                break;
            }
        }
    }

    public static void witcherRevive() {
        int witcherIndex = 6;
        if (heroesHealth[witcherIndex] <= 0) return;

        for (int i = 0; i < heroesHealth.length; i++) {
            if (i != witcherIndex && heroesHealth[i] == 0) {
                heroesHealth[i] = heroesHealth[witcherIndex];
                heroesHealth[witcherIndex] = 0;
                System.out.println("⚗ Witcher sacrificed himself to revive " + heroesAttackType[i] + "!");
                break;
            }
        }
    }

    public static void printStatistics() {
        System.out.println("🧿 Boss | Health: " + bossHealth + " | Damage: " + bossDamage +
                " | Defence: " + (bossDefence == null ? "None" : bossDefence));
        System.out.println("--------------------------------------------------");
        for (int i = 0; i < heroesHealth.length; i++) {
            System.out.println(heroesAttackType[i] +
                    " ❤ Health: " + heroesHealth[i] +
                    " ⚔ Damage: " + heroesDamage[i]);
        }
        if (message != null) {
            System.out.println(message);
        }
        System.out.println("--------------------------------------------------");
    }
}