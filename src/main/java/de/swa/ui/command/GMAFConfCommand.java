package de.swa.ui.command;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;

import javax.swing.JOptionPane;

import de.swa.ui.panels.LogPanel;

/**
 * class to encapsulate the Configuration Command.
 *
 * Opens conf/gmaf.local.config rather than conf/gmaf.config: the latter holds
 * the shared defaults and is tracked in git, the local file is git-ignored and
 * overrides it key by key (see de.swa.ui.Configuration in gmaf-mvr).
 **/
public class GMAFConfCommand extends AbstractCommand {
	static final File LOCAL_CONFIG = new File("conf" + File.separatorChar + "gmaf.local.config");

	public void execute() {
		try {
			boolean created = createIfMissing(LOCAL_CONFIG);
			Desktop.getDesktop().open(LOCAL_CONFIG);
			LogPanel.getCurrentInstance().addToLog((created ? "created and opened " : "opening ") + LOCAL_CONFIG.getPath()
					+ " (overrides conf" + File.separatorChar + "gmaf.config)");

		} catch (IOException e1) {
			JOptionPane.showMessageDialog(null, "File cannot be opened. Please make sure that you have the correct permissions and set a default application for .config files");
			LogPanel.getCurrentInstance().addToLog("error: " + e1);
			e1.printStackTrace();
		}
	}

	/** Writes a short explanatory header the first time; returns whether it did. */
	static boolean createIfMissing(File local) throws IOException {
		if (local.exists()) return false;
		File dir = local.getParentFile();
		if (dir != null) dir.mkdirs();
		Files.write(local.toPath(), Arrays.asList(
				"# Your own GMAF settings. This file is git-ignored and is read on top of",
				"# conf/gmaf.config: every key set here replaces that key's default.",
				"# Copy only the lines you want to change from conf/gmaf.config, e.g.",
				"#",
				"# collectionPath = /path/to/my/assets",
				"# graphCodeRepository = gc-my-assets",
				"#",
				"# Reload or restart GMAF after editing.",
				""), StandardCharsets.ISO_8859_1);
		return true;
	}
}
