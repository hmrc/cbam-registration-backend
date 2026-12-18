/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.cbamregistrationbackend.models.sectorRetrieval

import play.api.libs.functional.syntax.*
import play.api.libs.json.*
import uk.gov.hmrc.mongo.play.json.formats.MongoJavatimeFormats

import java.time.Instant

final case class CachedSectorInformation(
    id: String,
    sectorInformation: AllSectorInformation,
    lastUpdated: Instant
)

object CachedSectorInformation {

  val reads: Reads[CachedSectorInformation] =
    (
      (__ \ "_id").read[String] and
        (__ \ "sectorInformation").read[AllSectorInformation] and
        (__ \ "lastUpdated").read(MongoJavatimeFormats.instantFormat)
    )(CachedSectorInformation.apply _)

  val writes: OWrites[CachedSectorInformation] =
    (
      (__ \ "_id").write[String] and
        (__ \ "sectorInformation").write[AllSectorInformation] and
        (__ \ "lastUpdated").write(MongoJavatimeFormats.instantFormat)
    )(cached => (cached.id, cached.sectorInformation, cached.lastUpdated))

  implicit val format: OFormat[CachedSectorInformation] = OFormat(reads, writes)
}
