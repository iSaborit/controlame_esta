package app.network.handler;

import app.model.ContactListModel;
import app.model.User;
import app.model.UserProfileModel;
import app.network.NetworkListener;
import app.network.NetworkService;
import app.network.protocol.MessageEnvelope;
import app.network.protocol.Payload;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;

public class DiscoverHandler implements MessageHandler {
    private final NetworkService networkService;
    private final UserProfileModel userProfileModel;
    private final ContactListModel contactListModel;
    private final NetworkListener contactListener;

    public DiscoverHandler(NetworkService networkService, UserProfileModel userProfileModel,
                           ContactListModel contactListModel, NetworkListener contactListener) {
        this.networkService = networkService;
        this.userProfileModel = userProfileModel;
        this.contactListModel = contactListModel;
        this.contactListener = contactListener;
    }

    public DiscoverHandler(NetworkService networkService, UserProfileModel userProfileModel,
                           ContactListModel contactListModel) {
        this(networkService, userProfileModel, contactListModel, null);
    }

    @Override
    public void handle(MessageEnvelope msg, InetSocketAddress from) {
        User me = userProfileModel.getCurrentUser();
        if (me == null || !userProfileModel.isConnected() || me.getId().equals(msg.from())) {
            return;
        }

        long now = System.currentTimeMillis();
        List<Payload.PeerInfo> peers = new ArrayList<>();

        // add myself to the list
        peers.add(new Payload.PeerInfo(me.getId(), me.getUsername(), now, me.getIpAddress(), me.getPort()));

        // add my contacts to the list
        for (User contact : List.copyOf(contactListModel.getContacts())) {
            if (contact.getId().equals(me.getId())) continue;
            peers.add(new Payload.PeerInfo(contact.getId(), contact.getUsername(), contact.getLastSeen(),
                    contact.getIpAddress(), contact.getPort()));
        }

        networkService.sendPresenceAck(me.getId(), me.getUsername(), from, msg.seq(), peers);

        // Also add the peer who sent the discover request to our contact list
        if (contactListener != null) {
            String requesterUsername = (msg.payload() != null && msg.payload().username() != null)
                    ? msg.payload().username()
                    : null;
            if (requesterUsername != null) {
                User sender = new User(msg.from(), requesterUsername, from.getAddress());
                sender.setPort(from.getPort());
                sender.setLastSeen(now);
                contactListener.onPeerAnnounced(sender);
            }
        }
    }
}
