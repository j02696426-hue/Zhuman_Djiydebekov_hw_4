import java.util.Random;

public class Zhuman_Djiydebekov_hw_4 {
    public static int bossHealth = 700;
    public static int bossDamage = 50;
    public static String bossDefence;
    public static int[] heroesHealth = {290, 270, 250, 220, 500, 240, 280, 260};
    public static int[] heroesDamage = {20, 15, 10, 0, 5, 15, 0, 25};
    public static String[] heroesAttackType = {
            "Physical", "Magical", "Kinetic", "Medic", "Golem", "Lucky", "Witcher", "Thor"
    };

    public static int roundNumber;
    public static boolean bossStunned = false;
    public static boolean witcherUsedRevive = false;

    public static void main(String[] args) {
        printStatistics();
        while (!isGameOver()) {
            playRound();
        }
    }

    public static void playRound() {
        roundNumber++;
        System.out.println("\nROUND " + roundNumber + " ------------------");
        chooseBossDefence();
        if (!bossStunned) {
            bossAttacks();
        } else {
            System.out.println("Boss is stunned and skips this round!");
            bossStunned = false;
        }
        heroesAttack();
        medicHeal();
        printStatistics();
    }

    public static void chooseBossDefence() {
        Random random = new Random();
        int randomIndex = random.nextInt(3); // только первые 3 типа могут быть в защите
        bossDefence = heroesAttackType[randomIndex];
        System.out.println("Boss chose defence: " + bossDefence);
    }

    public static void bossAttacks() {
        Random random = new Random();
        boolean luckyDodged = random.nextInt(100) < 25; // 25% шанс уклонения

        for (int i = 0; i < heroesHealth.length; i++) {
            if (heroesHealth[i] > 0) {
                int damage = bossDamage;
                if (heroesAttackType[i].equals("Lucky") && luckyDodged) {
                    System.out.println("Lucky dodged the boss attack!");
                    continue;
                }
                // Golem получает 1/5 урона за всех
                if (heroesAttackType[i].equals("Golem")) {
                    damage = bossDamage / 5;
                }
                heroesHealth[i] -= damage;
                if (heroesHealth[i] < 0) heroesHealth[i] = 0;
            }
        }
    }

    public static void heroesAttack() {
        Random random = new Random();
        for (int i = 0; i < heroesDamage.length; i++) {
            if (heroesHealth[i] > 0 && bossHealth > 0) {
                int damage = heroesDamage[i];

                // Тор может оглушить босса (50%)
                if (heroesAttackType[i].equals("Thor")) {
                    boolean stunned = random.nextBoolean();
                    if (stunned) {
                        bossStunned = true;
                        System.out.println("Thor stunned the boss!");
                    }
                }

                // Ведьмак жертвует собой ради воскрешения
                if (heroesAttackType[i].equals("Witcher") && !witcherUsedRevive) {
                    int deadHeroIndex = getFirstDeadHero();
                    if (deadHeroIndex != -1) {
                        heroesHealth[deadHeroIndex] = heroesHealth[i];
                        heroesHealth[i] = 0;
                        witcherUsedRevive = true;
                        System.out.println("Witcher revived " + heroesAttackType[deadHeroIndex] + " and died himself.");
                    }
                }

                // Если тип защиты босса совпадает с атакой героя — критический урон
                if (bossDefence.equals(heroesAttackType[i])) {
                    int coefficient = random.nextInt(2, 11);
                    damage *= coefficient;
                    System.out.println("Critical damage from " + heroesAttackType[i] + ": " + damage);
                }

                bossHealth -= damage;
                if (bossHealth < 0) bossHealth = 0;
            }
        }
    }

    public static void medicHeal() {
        int medicIndex = getHeroIndex("Medic");
        if (medicIndex == -1 || heroesHealth[medicIndex] <= 0) return;

        int minHealth = Integer.MAX_VALUE;
        int weakHeroIndex = -1;

        for (int i = 0; i < heroesHealth.length; i++) {
            if (i != medicIndex && heroesHealth[i] > 0 && heroesHealth[i] < 100) {
                if (heroesHealth[i] < minHealth) {
                    minHealth = heroesHealth[i];
                    weakHeroIndex = i;
                }
            }
        }

        if (weakHeroIndex != -1) {
            heroesHealth[weakHeroIndex] += 50;
            System.out.println("Medic healed " + heroesAttackType[weakHeroIndex] + " (+50 HP)");
        }
    }

    public static int getFirstDeadHero() {
        for (int i = 0; i < heroesHealth.length; i++) {
            if (heroesHealth[i] == 0 && !heroesAttackType[i].equals("Witcher")) {
                return i;
            }
        }
        return -1;
    }

    public static int getHeroIndex(String name) {
        for (int i = 0; i < heroesAttackType.length; i++) {
            if (heroesAttackType[i].equals(name)) return i;
        }
        return -1;
    }

    public static boolean isGameOver() {
        if (bossHealth <= 0) {
            System.out.println("\nHeroes won!!!");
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
            System.out.println("\nBoss won!!!");
            return true;
        }
        return false;
    }

    public static void printStatistics() {
        System.out.println("-------------------------------------");
        System.out.println("Boss health: " + bossHealth + " damage: " + bossDamage + " defence: " + bossDefence);
        for (int i = 0; i < heroesHealth.length; i++) {
            System.out.println(heroesAttackType[i] + " health: " + heroesHealth[i] + " damage: " + heroesDamage[i]);
        }
        System.out.println("-------------------------------------");
    }
}

