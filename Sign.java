/* Tyler C Smith */

/** The warning sign in the village. Too heavy to take. */
public class Sign extends Item {
	private static final long serialVersionUID = 1L;

	public Sign() {
		super("sign", true);
	}

	@Override
	public void read() {
		if (Game.hasFlag("carved")) {
			Game.print("The sign says: TURN BACK. Underneath, someone carved: JK COME ON IN.");
		} else {
			Game.print("The sign says: TURN BACK. Someone has scratched underneath it: \"we're hungry.\"");
		}
	}
}
