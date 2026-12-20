// Notify 3 subscribers when a new video is uploaded using the Observer pattern
import java.util.ArrayList;
import java.util.List;

public class PracticeProblem5 {
    interface Observer {
        void update(String videoTitle);
    }

    interface Subject {
        void addObserver(Observer observer);
        void removeObserver(Observer observer);
        void notifyObservers();
    }

    static class VideoChannel implements Subject {
        private final List<Observer> observers = new ArrayList<>();
        private String latestVideo;

        void uploadVideo(String videoTitle) {
            latestVideo = videoTitle;
            notifyObservers();
        }

        @Override
        public void addObserver(Observer observer) {
            if (observer != null && !observers.contains(observer)) {
                observers.add(observer);
            }
        }

        @Override
        public void removeObserver(Observer observer) {
            observers.remove(observer);
        }

        @Override
        public void notifyObservers() {
            for (Observer observer : observers) {
                observer.update(latestVideo);
            }
        }
    }

    static class Subscriber implements Observer {
        private final String name;

        Subscriber(String name) {
            this.name = name;
        }

        @Override
        public void update(String videoTitle) {
            System.out.println(name + " received notification: " + videoTitle);
        }
    }

    public static void main(String[] args) {
        VideoChannel channel = new VideoChannel();
        channel.addObserver(new Subscriber("Subscriber 1"));
        channel.addObserver(new Subscriber("Subscriber 2"));
        channel.addObserver(new Subscriber("Subscriber 3"));

        channel.uploadVideo("Java Observer Pattern");
    }
}
