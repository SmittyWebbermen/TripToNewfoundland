/* Tyler C Smith */

// Lab 16: blocks an exit until it's beaten, distracted or scared off
public class Enemy extends NPC {
	private static final long serialVersionUID = 1L;

	private int health;
	private int maxHealth;
	private int minHit;
	private int maxHit;
	private int direction;   // exit it blocks
	private boolean beaten;
	private boolean distracted;

	public Enemy(String name, int health, int minHit, int maxHit, int direction) {
		super(name);
		this.health = health;
		this.maxHealth = health;
		this.minHit = minHit;
		this.maxHit = maxHit;
		this.direction = direction;
	}

	public boolean isGone() {
		return beaten || distracted;
	}

	public void distract() {
		distracted = true;
	}

	@Override
	public boolean blocks(int dir) {
		return !isGone() && dir == direction;
	}

	// One round per attack
	@Override
	public void attacked(Item weapon) {
		if (isGone()) {
			Game.print(goneText());
			return;
		}
		int hit = (weapon == null) ? Game.randomInt(2, 6) : weapon.getDamage();
		health = Math.max(0, health - hit);
		String with = (weapon == null) ? "your fists" : "the " + weapon.getName();
		Game.print("You hit with " + with + " for " + hit + ".   (" + getName() + ": " + health + ")");
		if (health == 0) {
			beaten = true;
			Game.addFlag(getName() + "Beaten");
			Game.print(winText());
			Game.print("Your health: " + Game.getHealth());
			return;
		}
		int back = Game.randomInt(minHit, maxHit);
		Game.damagePlayer(back);
		Game.print(hitText(back) + "   (you: " + Game.getHealth() + ")");
		if (Game.getHealth() == 0) {
			Game.gameOver(loseText());
		} else {
			Game.print("Attack again, eat something, or flee.");
		}
	}

	// Heals if the player runs off mid-fight
	@Override
	public void leave() {
		if (!isGone() && health < maxHealth) {
			health = maxHealth;
		}
	}

	@Override
	public void scare() {
		if (!isGone()) {
			distract();
			Game.addFlag(getName() + "Scared");
			Game.print(scareText());
		}
	}

	@Override
	public void arrive() {
		if (!isGone()) {
			Game.print(arriveText());
		}
	}

	@Override
	public void block() {
		Game.print(blockText());
	}

	// Each enemy fills these in
	public String arriveText() { return getName() + " is here."; }
	public String blockText() { return getName() + " is in the way."; }
	public String hitText(int damage) { return getName() + " hits you for " + damage + "."; }
	public String winText() { return "You beat " + getName() + "."; }
	public String loseText() { return getName() + " beats you."; }
	public String goneText() { return "There's nothing left to fight."; }
	public String scareText() { return getName() + " runs away."; }
}
