package com.dominikdorn.javavienna.portal.adapter.in.views.meetupsample;

import com.dominikdorn.javavienna.portal.usecase.meetup.GetExternalEventsUseCase;
import com.dominikdorn.javavienna.portal.usecase.meetup.GetExternalEventUseCase;
import com.dominikdorn.javavienna.portal.usecase.meetup.GetExternalEventWithRSVPsUseCase;
import com.dominikdorn.javavienna.portal.usecase.meetup.GetMeetupCurrentUserUseCase;
import com.dominikdorn.javavienna.portal.usecase.meetup.GetMeetupCurrentUserInGroupUseCase;
import com.dominikdorn.javavienna.portal.usecase.meetup.GetMeetupCurrentUserGroupsUseCase;
import com.dominikdorn.javavienna.portal.usecase.meetup.ExecuteMeetupLegacyQueryUseCase;
import com.dominikdorn.javavienna.portal.usecase.meetup.ExecuteMeetupNewQueryUseCase;
import com.vaadin.flow.component.Unit;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Hr;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

@PageTitle("Meetup Sample")
@Route("meetupsample")
@Menu(order = 10, icon = LineAwesomeIconUrl.USER_FRIENDS_SOLID)
@PermitAll
public class MeetupSampleView extends HorizontalLayout {

    private final GetMeetupCurrentUserUseCase getMeetupCurrentUserUseCase;
    private final GetMeetupCurrentUserInGroupUseCase getMeetupCurrentUserInGroupUseCase;
    private final GetMeetupCurrentUserGroupsUseCase getMeetupCurrentUserGroupsUseCase;
    private final ExecuteMeetupLegacyQueryUseCase executeMeetupLegacyQueryUseCase;
    private final ExecuteMeetupNewQueryUseCase executeMeetupNewQueryUseCase;
    private final GetExternalEventsUseCase getExternalEventsUseCase;
    private final GetExternalEventUseCase getExternalEventUseCase;
    private final GetExternalEventWithRSVPsUseCase getExternalEventWithRSVPsUseCase;

    private final Div content;

    public MeetupSampleView(
            GetMeetupCurrentUserUseCase getMeetupCurrentUserUseCase,
            GetMeetupCurrentUserInGroupUseCase getMeetupCurrentUserInGroupUseCase,
            GetMeetupCurrentUserGroupsUseCase getMeetupCurrentUserGroupsUseCase,
            ExecuteMeetupLegacyQueryUseCase executeMeetupLegacyQueryUseCase,
            ExecuteMeetupNewQueryUseCase executeMeetupNewQueryUseCase,
            GetExternalEventsUseCase getExternalEventsUseCase,
            GetExternalEventUseCase getExternalEventUseCase,
            GetExternalEventWithRSVPsUseCase getExternalEventWithRSVPsUseCase) {
        
        this.getMeetupCurrentUserUseCase = getMeetupCurrentUserUseCase;
        this.getMeetupCurrentUserInGroupUseCase = getMeetupCurrentUserInGroupUseCase;
        this.getMeetupCurrentUserGroupsUseCase = getMeetupCurrentUserGroupsUseCase;
        this.executeMeetupLegacyQueryUseCase = executeMeetupLegacyQueryUseCase;
        this.executeMeetupNewQueryUseCase = executeMeetupNewQueryUseCase;
        this.getExternalEventsUseCase = getExternalEventsUseCase;
        this.getExternalEventUseCase = getExternalEventUseCase;
        this.getExternalEventWithRSVPsUseCase = getExternalEventWithRSVPsUseCase;

        var getMe = new Button("Get Me");
        var getMeInGroups = new Button("Get me in Group");
        var getMyGroups = new Button("Get my groups");
        content = new Div();

        getMe.addClickListener(e -> {
            content.add(getMeetupCurrentUserUseCase.execute());
        });

        getMeInGroups.addClickListener(e -> {
            content.add(getMeetupCurrentUserInGroupUseCase.execute());
        });

        getMyGroups.addClickListener(e -> {
            content.add(getMeetupCurrentUserGroupsUseCase.execute());
        });

        var query = new TextField("Query");
        query.setWidth(500, Unit.PIXELS);
        var legacyQueryButton = new Button("Query absenden (legacy)");
        legacyQueryButton.addClickListener(e -> {
            content.add(executeMeetupLegacyQueryUseCase.execute(query.getValue()));
        });
        var queryButton = new Button("Query absenden (new)");
        queryButton.addClickListener(e -> {
            content.add(executeMeetupNewQueryUseCase.execute(query.getValue()));
        });




        var getEventsButton = new Button("Get events");
        getEventsButton.addClickListener(e -> {
                content.add(getExternalEventsUseCase.execute().toString());
        });

        var eventId = new TextField("Event ID");
        var getEventButton = new Button("Get event");
        getEventButton.addClickListener(e -> {
            content.add(getExternalEventUseCase.execute(eventId.getValue()).toString());
        });

        var getEventWithRSVPsButton = new Button("Get event with RSVPs");
        getEventWithRSVPsButton.addClickListener(e -> {
            content.add(getExternalEventWithRSVPsUseCase.execute(eventId.getValue()).toString());
        });

        var commands = new VerticalLayout();

        commands.add(getMe);
        commands.add(new Hr());
        commands.add(getMeInGroups);
        commands.add(new Hr());
        commands.add(getMyGroups);
        commands.add(new Hr());
        commands.add(query);
        commands.add(legacyQueryButton);
        commands.add(queryButton);
        commands.add(new Hr());
        commands.add(getEventsButton);
        commands.add(new Hr());
        commands.add(eventId);
        commands.add(getEventButton);
        commands.add(getEventWithRSVPsButton);
        var clear = new Button("Clear");
        clear.addClickListener(e -> {
            content.removeAll();
        });
        commands.add(clear);

        var display = new VerticalLayout(content);

        add(commands);
        add(display);

    }
}
