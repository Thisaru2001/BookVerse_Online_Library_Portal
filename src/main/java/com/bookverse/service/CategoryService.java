package com.bookverse.service;

import com.bookverse.beans.CategoryBean;
import com.bookverse.beans.MemberBean;
import com.bookverse.dao.TransactionManager;
import com.bookverse.exception.BusinessRuleException;
import com.bookverse.exception.DuplicateKeyException;
import com.bookverse.exception.NotFoundException;
import com.bookverse.exception.ValidationException;
import com.bookverse.repository.CategoryRepository;

import java.util.List;
import java.util.Map;

/** Book categories: readable by everyone, managed by administrators. */
public final class CategoryService {

    private final CategoryRepository categories;
    private final AccessControl access;
    private final TransactionManager transactions;

    CategoryService(CategoryRepository categories, AccessControl access,
                    TransactionManager transactions) {
        this.categories = categories;
        this.access = access;
        this.transactions = transactions;
    }

    public List<CategoryBean> getAllCategories() {
        return categories.findAll();
    }

    /** Returns the number of books by category id; empty categories are left out. */
    public Map<Integer, Integer> getBookCounts() {
        return categories.countBooks();
    }

    public CategoryBean getCategory(int id) {
        return categories.findById(id).orElseThrow(CategoryService::notFound);
    }

    public CategoryBean addCategory(MemberBean actor, CategoryBean category) {
        access.requireAdmin(actor);
        store(category, () -> categories.save(category));
        return category;
    }

    public void updateCategory(MemberBean actor, CategoryBean category) {
        access.requireAdmin(actor);
        store(category, () -> {
            if (!categories.update(category)) {
                throw notFound();
            }
        });
    }

    public void deleteCategory(MemberBean actor, int id) {
        access.requireAdmin(actor);
        transactions.runInTransaction(() -> {
            if (categories.hasBooks(id)) {
                throw new BusinessRuleException("This category still contains books");
            }
            if (!categories.delete(id)) {
                throw notFound();
            }
        });
    }

    private static void store(CategoryBean category, Runnable operation) {
        Map<String, String> errors = category.validate();
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        try {
            operation.run();
        } catch (DuplicateKeyException e) {
            throw new BusinessRuleException("A category with this name already exists");
        }
    }

    private static NotFoundException notFound() {
        return new NotFoundException("Category not found");
    }
}
