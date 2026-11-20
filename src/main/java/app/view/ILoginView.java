package app.view;

public interface ILoginView {
    void showError(String message);

    void clearError();

    void setSubmitDisabled(boolean disabled);

    void hideView();
}
