package ch.bdt.spike.spring.cloud.sercuredservice.core.model.fs;

import jakarta.persistence.Entity;

/**
 * Represents a directory.
 *
 * @author Ben Alex
 */
@Entity
public class Directory extends AbstractElement {

	/** The root directory. */
	public static final Directory ROOT_DIRECTORY = new Directory();

	public Directory() {
	}

	public Directory(String name, Directory parent) {
		super(name, parent);
	}

	@Override
	public String toString() {
		return "Directory[fullName='" + getFullName() + "'; name='" + getName() + "'; id='" + getId() + "'; parent='"
				+ getParent() + "']";
	}

}