/* Tyler C Smith */

// Prank: play it in the village for a dance party
public class Cassette extends Item {
	private static final long serialVersionUID = 1L;
	private static final String[] PRIZES = {"boa", "fedora", "tiara", "sombrero"};
	private boolean played;

	public Cassette() {
		super("cassette");
	}

	@Override
	public void uniqueCommand(String command) {
		if (!command.equals("play")) {
			super.uniqueCommand(command);
		} else if (!Game.hasItem(this)) {
			Game.print("Pick it up first.");
		} else if (!Game.getCurrentRoom().getName().equals("Abandoned Village")) {
			Game.print("You hum along to \"Road Trip Mix\" by yourself. It's not the same.");
		} else if (played) {
			Game.print("The villagers are still catching their breath.");
		} else {
			played = true;
			Game.addFlag("danced");
			String prize = PRIZES[Game.randomInt(0, PRIZES.length - 1)];
			Game.addInventoryItem(new StyleItem(prize));
			Game.print("You crank \"Road Trip Mix\" as loud as it goes. Doors creak open. One by one the villagers "
					+ "shuffle out... and start dancing. The old woman does the robot. Someone does a backflip.");
			Game.print("When the song ends, a sweaty villager hands you a " + prize + ". \"For the dance champion.\"");
		}
	}
}
