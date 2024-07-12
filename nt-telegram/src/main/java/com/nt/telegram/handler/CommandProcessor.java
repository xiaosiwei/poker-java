package com.nt.telegram.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.List;

@Lazy
@Component
@Slf4j
public class CommandProcessor {
    private final List<ITelegramHandler> handlers;

    @Autowired
    public CommandProcessor(List<ITelegramHandler> handlers) {
        this.handlers = handlers;
    }

    public void process(Update update) {
        for (ITelegramHandler handler : handlers) {
            try {
                if (handler.canHandle(update)) {
                    handler.handle(update);
                }
            } catch (Throwable t) {
                log.error("unknow exception", t);
            }
        }
    }
}