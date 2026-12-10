// Override toString in a Book class to print its details
package Object_Methods_Records_and_Enums.PracticeProblem10;

public class PracticeProblem10 {
    public static void main(String[] args) {
        Book book = new Book("The Alchemist", "Paulo Coelho", 1988);
        System.out.println(book);
    }

    static class Book {
        private String title;
        private String author;
        private int year;

        public Book(String title, String author, int year) {
            this.title = title;
            this.author = author;
            this.year = year;
        }

        @Override
        public String toString() {
            return "Title: " + title + ", Author: " + author + ", Year: " + year;
        }
    }
}