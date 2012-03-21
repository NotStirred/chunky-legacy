package se.llbit.chunky.world;

import java.awt.image.BufferedImage;

import se.llbit.resources.ImageLoader;

public interface MiscImages {
	BufferedImage face = ImageLoader.instance.get(Messages.getString("MiscImages.0")); //$NON-NLS-1$
	BufferedImage face_t = ImageLoader.instance.get(Messages.getString("MiscImages.1")); //$NON-NLS-1$
	BufferedImage home = ImageLoader.instance.get(Messages.getString("MiscImages.2")); //$NON-NLS-1$
	BufferedImage home_t = ImageLoader.instance.get(Messages.getString("MiscImages.3")); //$NON-NLS-1$
	BufferedImage clock = ImageLoader.instance.get(Messages.getString("MiscImages.4")); //$NON-NLS-1$
	BufferedImage load = ImageLoader.instance.get(Messages.getString("MiscImages.5")); //$NON-NLS-1$
	BufferedImage emptyLayer = ImageLoader.instance.get(Messages.getString("MiscImages.6")); //$NON-NLS-1$
	BufferedImage corruptLayer = ImageLoader.instance.get(Messages.getString("MiscImages.7")); //$NON-NLS-1$
}
