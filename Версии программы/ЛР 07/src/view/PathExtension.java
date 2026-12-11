package view;

/** Installs the complete tool set, including open and closed paths. */
final class PathExtension {
    static void install(ToolBox tools, Iterable<Tool> catalog) {
        for (Tool choice : catalog) tools.addToolButton(choice);
    }
}
