/* Tyler C Smith */

// Block the climb to Newfoundland. Fight them or throw the jar to sneak by.
public class Bandits extends Enemy {
	private static final long serialVersionUID = 1L;

	public Bandits() {
		super("bandits", 60, 6, 12, 4);   // 4 = up (Newfoundland)
	}

	@Override
	public void talk() {
		say("Nobody climbs out of this cave without going through us.");
	}

	@Override public String arriveText() { return "Two bandits sit by a fire under the ledges, blocking the way up."; }
	@Override public String blockText() { return "The bandits stand up and draw their knives. Not that way."; }
	@Override public String hitText(int damage) { return "The bandits hit you for " + damage + "."; }
	@Override public String winText() { return "The bandits drop their knives and run deeper into the cave. The way up is clear."; }
	@Override public String loseText() { return "The bandits take everything you have and leave you in the dark."; }
	@Override public String goneText() { return "The bandits are gone."; }
	@Override public String scareText() { return "\"GHOST!\" The bandits scream, trip over each other and run deeper into the cave. The way up is clear."; }
}
