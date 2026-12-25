package dev.cmh.tweaks;

import com.simibubi.create.CreateClient;
import com.simibubi.create.content.trains.graph.EdgePointType;
import com.simibubi.create.content.trains.graph.TrackGraph;
import com.simibubi.create.content.trains.graph.TrackNodeLocation;
import com.simibubi.create.content.trains.signal.TrackEdgePoint;
import com.simibubi.create.content.trains.station.GlobalStation;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;

/** Reads Create's classes: only called when Create is loaded (see {@link CreateStationMarkers}). */
final class CreateStations {
    private CreateStations() {
    }

    /** The named stations of the client's copy of the track network. */
    static Set<CreateStationMarkers.Station> read() throws ReflectiveOperationException {
        Set<CreateStationMarkers.Station> stations = new HashSet<>();
        for (TrackGraph graph : CreateClient.RAILWAYS.trackNetworks.values()) {
            for (GlobalStation station : graph.getPoints(EdgePointType.STATION)) {
                // The client gets the station block's position but not its dimension: take the track's.
                TrackNodeLocation track = firstNode(station);
                if (station.name == null || station.name.isBlank() || station.blockEntityPos == null
                        || track == null || track.dimension == null) continue;
                stations.add(new CreateStationMarkers.Station(station.name, station.blockEntityPos, track.dimension));
            }
        }
        return stations;
    }

    /** edgeLocation.getFirst(), read reflectively: its type (catnip's Couple) is nested in Create's jar, off the compile classpath. */
    private static TrackNodeLocation firstNode(TrackEdgePoint point) throws ReflectiveOperationException {
        Field field = TrackEdgePoint.class.getField("edgeLocation");
        Object couple = field.get(point);
        Object first = couple == null ? null : couple.getClass().getMethod("getFirst").invoke(couple);
        return first instanceof TrackNodeLocation node ? node : null;
    }
}
