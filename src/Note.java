/* Tyler C Smith */

/** A hint from Dad, pinned to the table at Home. */
public class Note extends Item {
	private static final long serialVersionUID = 1L;

	public Note() {
		super("note");
	}

	@Override
	public void read() {
		Game.print("\"The villagers will trade for food. Everything you need is in the cellar.\" - Dad");
	}
}
