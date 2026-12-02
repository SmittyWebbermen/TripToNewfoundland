/* Tyler C Smith */

// Secret cheat: wear it to scare everyone in the room
public class Sheet extends Item {
	private static final long serialVersionUID = 1L;

	public Sheet() {
		super("sheet");
	}

	@Override
	public void uniqueCommand(String command) {
		if (!command.equals("wear")) {
			super.uniqueCommand(command);
			return;
		}
		if (!Game.hasItem(this)) {
			Game.print("Pick it up first.");
			return;
		}
		Game.print("You throw the sheet over your head. BOOOOO.");
		if (Game.getCurrentRoom().getNPCs().isEmpty()) {
			Game.print("Nobody's around to see it.");
			return;
		}
		Game.addFlag("ghost");
		for (NPC npc : Game.getCurrentRoom().getNPCs()) {
			npc.scare();
		}
	}
}
