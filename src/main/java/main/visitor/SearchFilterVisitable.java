package main.visitor;


public interface SearchFilterVisitable {
    boolean accept(SearchFilterVisitor visitor);
}
