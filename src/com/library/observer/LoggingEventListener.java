package com.library.observer;

import java.util.logging.Logger;

public class LoggingEventListener implements LibraryEventListener {
    private static final Logger logger = Logger.getLogger(LoggingEventListener.class.getName());

    @Override
    public void onEvent(LibraryEvent event) {
        switch (event.getType()) {
            case BOOK_ADDED:
            case BOOK_RETURNED:
                logger.info(event.getMessage());
                break;
            case BOOK_REMOVED:
                logger.warning(event.getMessage());
                break;
            case BOOK_CHECKED_OUT:
                logger.info(event.getMessage());
                break;
        }
    }
}
