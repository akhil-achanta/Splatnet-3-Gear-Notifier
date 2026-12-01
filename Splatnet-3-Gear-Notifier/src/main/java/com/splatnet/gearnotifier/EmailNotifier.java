package com.splatnet.gearnotifier;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.ArrayList;
import java.util.Properties;

/** Sends an email listing the gear that matched a rule and showed up in the shop. 
 * Hopefully I can also add just normal app notifications eventually.
*/
public class EmailNotifier {
    private String host;
    private int port;
    private String user;
    private String password;
    private String from;
    private String to;

    public EmailNotifier(String host, int port, String user, String password, String from, String to) {
        this.host = host;
        this.port = port;
        this.user = user;
        this.password = password;
        this.from = from;
        this.to = to;
    }

    /** found.get(i) matched the rule matchedRules.get(i). */
    public void send(ArrayList<GearItem> found, ArrayList<Rule> matchedRules) throws MessagingException {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        Session session = Session.getInstance(props);

        String body = "Gear you wanted is in the Splatnet 3 shop:\n\n";
        for (int i = 0; i < found.size(); i++) {
            GearItem item = found.get(i);
            body = body + "- " + item.getName() + " (" + item.getBrand() + "), "
                    + item.getAbility() + ", " + item.getPrice() + " coins ["
                    + item.getSection() + "]\n"
                    + "    matched rule: " + matchedRules.get(i) + "\n";
        }
        body = body + "\nShop data from https://splatoon3.ink\n";

        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(from));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        message.setSubject("Splatnet 3: " + found.size() + " wanted gear item(s) in the shop");
        message.setText(body);

        Transport transport = session.getTransport("smtp");
        transport.connect(host, port, user, password);
        transport.sendMessage(message, message.getAllRecipients());
        transport.close();
    }
}
