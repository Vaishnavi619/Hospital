import { AvailableSlotDto } from "./available-slot.model";

export interface DoctorSummary {
  doctorId: number;
  doctorName: string;
  specialization: string;
  todayAvailableSlots: AvailableSlotDto[] | null;
}
