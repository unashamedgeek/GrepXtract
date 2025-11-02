import burp.api.montoya.BurpExtension;
import burp.api.montoya.MontoyaApi;
import context.GrepXtractContextMenu;
import ui.GrepXtractTab;

public class Extension implements BurpExtension {
    private MontoyaApi api;
    private GrepXtractTab mainTab;

    @Override
    public void initialize(MontoyaApi montoyaApi) {
        this.api = montoyaApi;

        // Set extension name
        api.extension().setName("GrepXtract");

        // Create and register main UI tab
        mainTab = new GrepXtractTab(api);
        api.userInterface().registerSuiteTab("GrepXtract", mainTab);

        // Register context menu
        GrepXtractContextMenu contextMenu = new GrepXtractContextMenu(api, mainTab);
        api.userInterface().registerContextMenuItemsProvider(contextMenu);

        // Register unload handler for cleanup
        api.extension().registerUnloadingHandler(() -> {
            api.logging().logToOutput("GrepXtract unloading...");
            mainTab.cleanup();
        });

        // Log successful initialization
        api.logging().logToOutput("GrepXtract extension loaded successfully");
    }
}