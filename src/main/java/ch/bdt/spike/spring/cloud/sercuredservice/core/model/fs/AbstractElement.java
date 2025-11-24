package ch.bdt.spike.spring.cloud.sercuredservice.core.model.fs;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Base implementation for a element.
 *
 * @author Ben Alex
 */
@MappedSuperclass
@Getter
@Setter
public abstract class AbstractElement {

    /**
     * The name of this token (a filename or directory segment name).
     */
    private String name;

    /**
     * The parent of this token (a directory, or null if referring to root).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    //@Fetch(FetchMode.SELECT)
    @JoinColumn(name = "parent_id")
    private Directory parent;

    /**
     * The database identifier for this object (null if not persisted).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    /**
     * Constructor to use to represent a root element. A root element has an id of -1.
     */
    protected AbstractElement() {
    }

    /**
     * Constructor to use to represent a non-root element.
     *
     * @param name   name for this element (required, cannot be "/")
     * @param parent for this element (required, cannot be null)
     */
    protected AbstractElement(String name, Directory parent) {
        this.name = name;
        this.parent = parent;
    }

    public Long getId() {
        return this.id;
    }

    /**
     * Gets the name of this element.
     *
     * @return the name of this token (never null, although will be "/" if root, otherwise
     * it won't include separators)
     */
    public String getName() {
        return this.name;
    }

    @JsonIgnore
    public Directory getParent() {
        return this.parent;
    }

    /**
     * Gets the fully-qualified name of this element, including any parents.
     *
     * @return the fully-qualified name of this element, including any parents
     */
    public String getFullName() {
        List<String> strings = new ArrayList<>();
        AbstractElement currentElement = this;
        while (currentElement != null) {
            strings.addFirst(currentElement.getName());
            currentElement = currentElement.getParent();
        }

        StringBuilder sb = new StringBuilder();
        String lastCharacter = null;
        for (String token : strings) {
            if (!"/".equals(lastCharacter) && lastCharacter != null) {
                sb.append("/");
            }
            sb.append(token);
            lastCharacter = token.substring(token.length() - 1);
        }
        return sb.toString();
    }

}