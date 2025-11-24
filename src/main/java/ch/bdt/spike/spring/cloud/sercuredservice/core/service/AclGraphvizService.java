package ch.bdt.spike.spring.cloud.sercuredservice.core.service;

import ch.bdt.spike.spring.cloud.sercuredservice.core.model.acl.graph.AclEntry;
import ch.bdt.spike.spring.cloud.sercuredservice.core.model.acl.graph.AclNode;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import guru.nidi.graphviz.engine.Format;
import guru.nidi.graphviz.engine.Graphviz;
import guru.nidi.graphviz.model.Factory;
import guru.nidi.graphviz.model.Graph;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static guru.nidi.graphviz.attribute.Attributes.attr;
import static guru.nidi.graphviz.model.Factory.node;

@Service
public class AclGraphvizService {

    private final JdbcTemplate jdbc;

    public AclGraphvizService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public String generateDot() {
        List<AclNode> nodes = loadNodes();

        StringBuilder dot = new StringBuilder("digraph ACL {\n");
        dot.append("  node [shape=box, fontsize=10];\n");

        for (AclNode n : nodes) {
            dot.append("  \"")
               .append(n.id())
               .append("\" [label=\"")
               .append(escapeLabel(n.name()))
               .append("\\n")
               .append(escapeLabel(formatAcl(n.entries())))
               .append("\"];\n");

            if (n.parentId() != null) {
                dot.append("  \"").append(n.parentId()).append("\" -> \"").append(n.id()).append("\";\n");
            }
        }

        dot.append("}\n");
        return dot.toString();
    }

    public String generateSvg() throws IOException {
        String dot = generateDot();
        return Graphviz.fromString(dot).render(Format.SVG).toString();
        //Graph g = createGraph(loadNodes());
        //return Graphviz.fromGraph(g).render(Format.SVG).toString();
    }

    // ---- helpers -------------------------------------------------

    public Graph createGraph(List<AclNode> aNodes) {
        Graph g = Factory.graph("ACL")
                         .graphAttr()
                         .with(attr("rankdir", "LR"),
                               attr("bgcolor", "#fcfcfc"),
                               attr("ranksep", "0.4"),
                               attr("nodesep", "0.35"))
                         .nodeAttr()
                         .with(attr("shape", "box"),
                               attr("style", "filled"),
                               attr("fillcolor", "#e7f5ff"),
                               attr("fontname", "Arial"),
                               attr("fontsize", "10"),
                               attr("margin", "0.2"));
        for (AclNode n : aNodes) {
            g = g.with(node(String.valueOf(n.id())));
            if (n.parentId() != null) g = g.with(node(String.valueOf(n.parentId())).link(node(String.valueOf(n.id()))));
        }
        return g;
    }

    private List<AclNode> loadNodes() {
        // On concatène les nodes directory et file
        return Stream.concat(loadNodes("directory").stream(), loadNodes("file").stream()).collect(Collectors.toList());
    }

    private List<AclNode> loadNodes(String aTableName) {
        String vSql = """
                SELECT
                      o.id,
                      o.parent_id,
                      o.name,
                      oi.entries_inheriting,
                      json_agg(
                          json_build_object(
                              'sid', s.sid,
                              'mask', e.mask,
                              'granting', e.granting
                          )
                      ) AS acl_entries
                  FROM %s o
                  LEFT JOIN acl_object_identity oi ON CAST(oi.object_id_identity as INT) = o.id
                  LEFT JOIN acl_entry e ON e.acl_object_identity = oi.id
                  LEFT JOIN acl_sid s ON s.id = e.sid
                  GROUP BY o.id, o.parent_id, o.name, oi.entries_inheriting
                  ORDER BY o.parent_id NULLS FIRST, o.id;
                """.formatted(aTableName);
        return jdbc.query(vSql, (rs, rowNum) -> {
            Long id = rs.getLong("id");
            Long parentId = rs.getObject("parent_id", Long.class);
            String name = rs.getString("name");
            boolean entriesInheriting = rs.getBoolean("entries_inheriting");

            String json = rs.getString("acl_entries");
            List<AclEntry> entries = parseJson(json);

            return new AclNode(id, parentId, name, entries, entriesInheriting);
        });
    }

    private List<AclEntry> parseJson(String json) {
        if (json == null || json.equals("null")) return List.of();
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(json, new TypeReference<>() {
            });
        } catch (Exception e) {
            return List.of();
        }
    }

    private String formatAcl(List<AclEntry> entries) {
        if (entries == null || entries.isEmpty()) return "(no ACL)";
        return entries.stream()
                      .map(e -> e.sid() + ":" + e.mask() + (e.granting() ? "✔" : "✘"))
                      .collect(Collectors.joining("\\n"));
    }

    private String escapeLabel(String s) {
        return s.replace("\"", "\\\"");
    }


}



