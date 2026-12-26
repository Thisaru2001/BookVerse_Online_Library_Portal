-- Sample data, inserted once into a new database. Demo accounts are created in
-- DatabaseInitializer, because their passwords have to be hashed.

INSERT INTO categories (name, description) VALUES
    ('Programming', 'Software development, algorithms and design'),
    ('Science', 'Physics, astronomy and biology'),
    ('History', 'People, societies and events of the past'),
    ('Fiction', 'Novels and classic literature'),
    ('Fantasy', 'Imaginary worlds and adventures'),
    ('Psychology', 'The mind, behaviour and habits');

INSERT INTO books (isbn, title, author, publisher, description, category_id, publication_year,
                   total_copies, available_copies)
SELECT b.isbn, b.title, b.author, b.publisher, b.description, c.id, b.publication_year,
       b.copies, b.copies
FROM (VALUES
    ('9780134685991', 'Effective Java', 'Joshua Bloch', 'Addison-Wesley',
     'Best practices for writing clear, robust and efficient Java programs.', 'Programming', 2018, 4),
    ('9780132350884', 'Clean Code', 'Robert C. Martin', 'Prentice Hall',
     'Principles and case studies for writing readable, maintainable code.', 'Programming', 2008, 3),
    ('9780201633610', 'Design Patterns',
     'Erich Gamma, Richard Helm, Ralph Johnson, John Vlissides', 'Addison-Wesley',
     'The classic catalogue of reusable object-oriented designs.', 'Programming', 1994, 2),
    ('9780321349606', 'Java Concurrency in Practice', 'Brian Goetz', 'Addison-Wesley',
     'How to write correct and scalable concurrent Java programs.', 'Programming', 2006, 2),
    ('9780262033848', 'Introduction to Algorithms',
     'Thomas H. Cormen, Charles E. Leiserson, Ronald L. Rivest, Clifford Stein', 'MIT Press',
     'A comprehensive textbook on algorithms and data structures.', 'Programming', 2009, 3),
    ('9780135957059', 'The Pragmatic Programmer', 'David Thomas, Andrew Hunt', 'Addison-Wesley',
     'Practical advice on the craft of software development.', 'Programming', 2019, 3),
    ('9780553380163', 'A Brief History of Time', 'Stephen Hawking', 'Bantam',
     'An introduction to the universe, black holes and the nature of time.', 'Science', 1998, 3),
    ('9780345539434', 'Cosmos', 'Carl Sagan', 'Ballantine Books',
     'A journey through the universe and the history of science.', 'Science', 2013, 2),
    ('9780198788607', 'The Selfish Gene', 'Richard Dawkins', 'Oxford University Press',
     'Evolution explained from the point of view of the gene.', 'Science', 2016, 2),
    ('9780062316097', 'Sapiens: A Brief History of Humankind', 'Yuval Noah Harari', 'Harper',
     'How humans came to dominate the planet.', 'History', 2015, 4),
    ('9780393317558', 'Guns, Germs, and Steel', 'Jared Diamond', 'W. W. Norton',
     'Why societies developed differently on different continents.', 'History', 1999, 2),
    ('9780451524935', '1984', 'George Orwell', 'Signet Classic',
     'A novel about life under total surveillance.', 'Fiction', 1961, 5),
    ('9780061120084', 'To Kill a Mockingbird', 'Harper Lee', 'Harper Perennial',
     'A story of justice and childhood in the American South.', 'Fiction', 2006, 3),
    ('9780141439518', 'Pride and Prejudice', 'Jane Austen', 'Penguin Classics',
     'Elizabeth Bennet, Mr Darcy and the perils of first impressions.', 'Fiction', 2002, 3),
    ('9780743273565', 'The Great Gatsby', 'F. Scott Fitzgerald', 'Scribner',
     'Wealth, love and illusion in the Jazz Age.', 'Fiction', 2004, 1),
    ('9780547928227', 'The Hobbit', 'J. R. R. Tolkien', 'Houghton Mifflin Harcourt',
     'Bilbo Baggins joins a quest to win back a treasure from a dragon.', 'Fantasy', 2012, 4),
    ('9780374533557', 'Thinking, Fast and Slow', 'Daniel Kahneman', 'Farrar, Straus and Giroux',
     'The two systems that drive the way we think.', 'Psychology', 2013, 2),
    ('9780735211292', 'Atomic Habits', 'James Clear', 'Avery',
     'How small changes in behaviour add up to remarkable results.', 'Psychology', 2018, 3)
) AS b (isbn, title, author, publisher, description, category, publication_year, copies)
JOIN categories c ON c.name = b.category;

INSERT INTO announcements (title, content, category, published_at, active) VALUES
    ('Welcome to BookVerse',
     'Search the catalogue, reserve books and keep track of your loans online.',
     'GENERAL', CURRENT_TIMESTAMP, TRUE),
    ('New programming titles',
     'The Programming section now includes The Pragmatic Programmer and Effective Java.',
     'NEW_ARRIVAL', CURRENT_TIMESTAMP, TRUE),
    ('Monthly reading circle',
     'Join us on the first Saturday of each month to discuss a book chosen by members.',
     'EVENT', CURRENT_TIMESTAMP, TRUE);
