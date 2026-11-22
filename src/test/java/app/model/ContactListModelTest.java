package app.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

public class ContactListModelTest {

    private ContactListModel model;
    private RecordingObserver observer;
    private InetAddress localhost;

    private static class RecordingObserver implements ContactListObserver {
        final List<User> added = new ArrayList<>();
        final List<User> updated = new ArrayList<>();
        final List<User> removed = new ArrayList<>();

        @Override
        public void onContactAdded(User user) {
            added.add(user);
        }

        @Override
        public void onContactUpdated(User user) {
            updated.add(user);
        }

        @Override
        public void onContactRemoved(User user) {
            removed.add(user);
        }
    }

    @Before
    public void setUp() throws Exception {
        model = new ContactListModel();
        observer = new RecordingObserver();
        model.addObserver(observer);
        localhost = InetAddress.getByName("127.0.0.1");
    }

    @Test
    public void addAndRemoveContactNotifiesObserver() {
        User alice = new User("id-1", "alice", localhost);
        model.addContact(alice);

        assertEquals(1, model.getContacts().size());
        assertEquals(1, observer.added.size());
        assertEquals("alice", observer.added.get(0).getUsername());

        model.removeContact("id-1");
        assertTrue(model.getContacts().isEmpty());
        assertEquals(1, observer.removed.size());
    }

    @Test
    public void addExistingContactUpdatesFields() {
        User alice = new User("id-1", "alice", localhost);
        alice.setPort(5000);
        model.addContact(alice);

        User updatedAlice = new User("id-1", "alice_2", localhost);
        updatedAlice.setPort(6000);
        model.addContact(updatedAlice);

        assertEquals(1, model.getContacts().size());
        assertEquals("alice_2", model.getContacts().get(0).getUsername());
        assertEquals(6000, model.getContacts().get(0).getPort());
        assertEquals(1, observer.updated.size());
    }

    @Test
    public void updateContactUsernameNotifiesObserver() {
        model.addContact(new User("id-1", "alice", localhost));
        model.updateContactUsername("id-1", "alicia");

        assertEquals("alicia", model.getContacts().get(0).getUsername());
        assertEquals(1, observer.updated.size());
    }

    @Test
    public void clearRemovesAllContactsAndNotifies() {
        model.addContact(new User("id-1", "alice", localhost));
        model.addContact(new User("id-2", "bob", localhost));
        model.clear();

        assertTrue(model.getContacts().isEmpty());
        assertEquals(2, observer.removed.size());
    }
}
