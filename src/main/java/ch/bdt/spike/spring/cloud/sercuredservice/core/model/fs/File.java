package ch.bdt.spike.spring.cloud.sercuredservice.core.model.fs;

import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

/**
 * Represents a File.
 *
 * @author Ben Alex
 */
@Entity
@NoArgsConstructor
public class File extends AbstractElement {

    /**
     * Content of the file, which can be null.
     */
    private String content;


    public File(String name, Directory parent) {
        super(name, parent);
    }

    public String getContent() {
        return this.content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    @Override
    public String toString() {
        return "File[fullName='" + getFullName() + "'; name='" + getName() + "'; id='" + getId() + "'; content="
               + getContent() + "'; parent='" + getParent() + "']";
    }

}