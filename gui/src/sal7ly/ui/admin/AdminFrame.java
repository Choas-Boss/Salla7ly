package sal7ly.ui.admin;

import sal7ly.api.AdminApi;
import sal7ly.api.ApiClient;
import sal7ly.model.Models.UserInfo;
import javax.swing.*;

public class AdminFrame extends JFrame
{
    public AdminFrame(ApiClient client, UserInfo me)
    {
        super("Fix It for Me - Admin (" + me.fullName() + ")");

        var api = new AdminApi(client);
        var tabs = new JTabbedPane();

        tabs.addTab("Verification Queue", new QueuePanel(api));
        tabs.addTab("Users", new UsersPanel(api));

        setContentPane(tabs);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 620);
        setLocationRelativeTo(null);
    }
}