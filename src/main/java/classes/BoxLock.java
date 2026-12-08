package classes;

import java.io.File;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class BoxLock {
    private ReadWriteLock lock;
    private File file;
    private long lastReadID;
    private long lastRecivedID;

    public BoxLock(File file, Long id) {
        this.lock = new ReentrantReadWriteLock();
        this.file = file;
        this.lastReadID = id;
        this.lastRecivedID = -1L;
    }

    public ReadWriteLock getLock() {
        return lock;
    }

    public void setLastReadID(Long id) {
        this.lastReadID = id;
    }

    public Long getLastReadID() {
        return lastReadID;
    }

    public Long getLastRecived() {
        return lastRecivedID;
    }

    public void setLastRecived(long ID) {
        lastRecivedID = ID;
    }

    public File getFile() {
        return file;
    }
}