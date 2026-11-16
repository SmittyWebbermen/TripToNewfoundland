/* Tyler C Smith */

/** Read it to learn how to climb out of the cave. (Named TrailMap so it doesn't clash with Java's Map.) */
public class TrailMap extends Item {
	private static final long serialVersionUID = 1L;

	public TrailMap() {
		super("map");
	}

	@Override
	public void read() {
		Game.print("The map shows a cave south of the woods. Inside, a path of ledges leads UP to Newfoundland.");
	}
}
